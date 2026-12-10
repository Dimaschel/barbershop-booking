package ru.lab1pi.barbershop.repository;

import ru.lab1pi.barbershop.domain.Service;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRepository extends JpaRepository<Service, Long> {
    List<Service> findByActiveTrueOrderByNameAsc();
}
