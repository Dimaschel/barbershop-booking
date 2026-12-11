package ru.lab1pi.barbershop.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.lab1pi.barbershop.domain.Booking;
import ru.lab1pi.barbershop.domain.Barber;
import ru.lab1pi.barbershop.domain.Service;
import ru.lab1pi.barbershop.repository.BarberRepository;
import ru.lab1pi.barbershop.repository.ServiceRepository;
import ru.lab1pi.barbershop.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingController {
    private final BookingService bookingService;
    private final BarberRepository barberRepository;
    private final ServiceRepository serviceRepository;

    public BookingController(BookingService bookingService,
                              BarberRepository barberRepository,
                              ServiceRepository serviceRepository) {
        this.bookingService = bookingService;
        this.barberRepository = barberRepository;
        this.serviceRepository = serviceRepository;
    }

    @GetMapping("/services")
    public List<Service> services() { return serviceRepository.findByActiveTrueOrderByNameAsc(); }

    @GetMapping("/barbers")
    public List<Barber> barbers() { return barberRepository.findByActiveTrueOrderByNameAsc(); }

    @GetMapping("/barbers/{barberId}/slots")
    public List<LocalDateTime> availableSlots(
            @PathVariable Long barberId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return bookingService.findAvailableSlots(barberId, date);
    }

    @GetMapping("/bookings")
    public List<BookingResponse> bookings(@RequestParam String clientName) {
        return bookingService.findForClient(clientName).stream().map(BookingResponse::from).toList();
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest request) {
        return BookingResponse.from(bookingService.create(
                request.clientName(), request.barberId(), request.serviceId(), request.appointmentAt()));
    }

    @DeleteMapping("/bookings/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id, @RequestParam String clientName) {
        bookingService.cancel(id, clientName);
    }

    public record CreateBookingRequest(
            @NotBlank String clientName,
            @NotNull Long barberId,
            @NotNull Long serviceId,
            @NotNull @Future LocalDateTime appointmentAt) {}

    public record BookingResponse(Long id, String clientName, Long barberId, String barberName,
                                  Long serviceId, String serviceName, LocalDateTime appointmentAt, String status) {
        static BookingResponse from(Booking booking) {
            return new BookingResponse(booking.getId(), booking.getClientName(), booking.getBarber().getId(),
                    booking.getBarber().getName(), booking.getService().getId(), booking.getService().getName(),
                    booking.getAppointmentAt(), booking.getStatus().name());
        }
    }
}
