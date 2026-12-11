package ru.lab1pi.barbershop.service;

import ru.lab1pi.barbershop.domain.Barber;
import ru.lab1pi.barbershop.domain.Booking;
import ru.lab1pi.barbershop.domain.BookingStatus;
import ru.lab1pi.barbershop.domain.Service;
import ru.lab1pi.barbershop.repository.BarberRepository;
import ru.lab1pi.barbershop.repository.BookingRepository;
import ru.lab1pi.barbershop.repository.ServiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@Component
public class BookingService {
    private static final LocalTime OPENING_TIME = LocalTime.of(9, 0);
    private static final LocalTime CLOSING_TIME = LocalTime.of(18, 0);
    private static final int SLOT_MINUTES = 30;

    private final BookingRepository bookingRepository;
    private final BarberRepository barberRepository;
    private final ServiceRepository serviceRepository;

    public BookingService(BookingRepository bookingRepository,
                          BarberRepository barberRepository,
                          ServiceRepository serviceRepository) {
        this.bookingRepository = bookingRepository;
        this.barberRepository = barberRepository;
        this.serviceRepository = serviceRepository;
    }

    public Booking create(String clientName, Long barberId, Long serviceId, LocalDateTime appointmentAt) {
        if (bookingRepository.existsByBarberIdAndAppointmentAtAndStatus(barberId, appointmentAt, BookingStatus.CREATED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Это время уже занято");
        }
        Barber barber = barberRepository.findById(barberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Барбер не найден"));
        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Услуга не найдена"));
        return bookingRepository.save(new Booking(clientName, barber, service, appointmentAt));
    }

    public List<LocalDateTime> findAvailableSlots(Long barberId, LocalDate date) {
        Barber barber = barberRepository.findById(barberId)
                .filter(Barber::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Барбер не найден"));

        if (date.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя выбрать дату в прошлом");
        }

        LocalDateTime from = date.atTime(OPENING_TIME);
        LocalDateTime to = date.atTime(CLOSING_TIME);
        Set<LocalDateTime> bookedSlots = new HashSet<>(bookingRepository
                .findByBarberIdAndAppointmentAtGreaterThanEqualAndAppointmentAtLessThanAndStatus(
                        barber.getId(), from, to, BookingStatus.CREATED)
                .stream()
                .map(Booking::getAppointmentAt)
                .toList());

        LocalDateTime now = LocalDateTime.now();
        return Stream.iterate(from, slot -> slot.isBefore(to), slot -> slot.plusMinutes(SLOT_MINUTES))
                .filter(slot -> !bookedSlots.contains(slot))
                .filter(slot -> !slot.isBefore(now))
                .toList();
    }

    public List<Booking> findForClient(String clientName) {
        return bookingRepository.findByClientNameIgnoreCaseOrderByAppointmentAtAsc(clientName);
    }

    public void cancel(Long id, String clientName) {
        Booking booking = bookingRepository.findByIdAndClientNameIgnoreCase(id, clientName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));
        booking.cancel();
        bookingRepository.save(booking);
    }
}
