package ru.lab1pi.barbershop.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings", uniqueConstraints = @UniqueConstraint(columnNames = {"barber_id", "appointment_at"}))
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String clientName;
    private LocalDateTime appointmentAt;

    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.CREATED;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "barber_id", nullable = false)
    private Barber barber;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;

    protected Booking() {
    }

    public Booking(String clientName, Barber barber, Service service, LocalDateTime appointmentAt) {
        this.clientName = clientName;
        this.barber = barber;
        this.service = service;
        this.appointmentAt = appointmentAt;
    }

    public Long getId() { return id; }
    public String getClientName() { return clientName; }
    public LocalDateTime getAppointmentAt() { return appointmentAt; }
    public BookingStatus getStatus() { return status; }
    public Barber getBarber() { return barber; }
    public Service getService() { return service; }

    public void cancel() { this.status = BookingStatus.CANCELLED; }
}
