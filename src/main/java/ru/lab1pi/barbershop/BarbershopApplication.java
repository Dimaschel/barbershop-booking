package ru.lab1pi.barbershop;

import ru.lab1pi.barbershop.domain.Barber;
import ru.lab1pi.barbershop.domain.Service;
import ru.lab1pi.barbershop.repository.BarberRepository;
import ru.lab1pi.barbershop.repository.ServiceRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class BarbershopApplication {

    public static void main(String[] args) {
        SpringApplication.run(BarbershopApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(ServiceRepository services, BarberRepository barbers) {
        return args -> {
            if (services.count() == 0) {
                services.save(new Service("Мужская стрижка", 60, new BigDecimal("1500.00")));
                services.save(new Service("Оформление бороды", 30, new BigDecimal("900.00")));
            }
            if (barbers.count() == 0) {
                barbers.save(new Barber("Иван", "Мужские стрижки"));
                barbers.save(new Barber("Алексей", "Стрижки и борода"));
            }
        };
    }
}
