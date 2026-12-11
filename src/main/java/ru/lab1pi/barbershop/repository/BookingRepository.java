package ru.lab1pi.barbershop.repository;

import ru.lab1pi.barbershop.domain.Booking;
import ru.lab1pi.barbershop.domain.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByBarberIdAndAppointmentAtAndStatus(Long barberId, LocalDateTime appointmentAt, BookingStatus status);
    List<Booking> findByBarberIdAndAppointmentAtGreaterThanEqualAndAppointmentAtLessThanAndStatus(
            Long barberId, LocalDateTime from, LocalDateTime to, BookingStatus status);
    List<Booking> findByClientNameIgnoreCaseOrderByAppointmentAtAsc(String clientName);
    Optional<Booking> findByIdAndClientNameIgnoreCase(Long id, String clientName);
}
