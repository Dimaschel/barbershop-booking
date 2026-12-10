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
import java.util.List;

@Component
public class BookingService {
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
