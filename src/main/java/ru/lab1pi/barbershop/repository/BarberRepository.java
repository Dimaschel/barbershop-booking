package ru.lab1pi.barbershop.repository;

import ru.lab1pi.barbershop.domain.Barber;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BarberRepository extends JpaRepository<Barber, Long> {
    List<Barber> findByActiveTrueOrderByNameAsc();
}
