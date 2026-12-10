package ru.lab1pi.barbershop;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Map;

import ru.lab1pi.barbershop.domain.Barber;
import ru.lab1pi.barbershop.domain.Service;
import ru.lab1pi.barbershop.repository.BarberRepository;
import ru.lab1pi.barbershop.repository.BookingRepository;
import ru.lab1pi.barbershop.repository.ServiceRepository;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BarbershopApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BarberRepository barberRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private BookingRepository bookingRepository;

    private Barber barber;
    private Service service;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        barber = barberRepository.findByActiveTrueOrderByNameAsc().get(0);
        service = serviceRepository.findByActiveTrueOrderByNameAsc().get(0);
    }

    @Test
    void contextLoads() {
    }

    @Test
    void createsBookingWithValidData() throws Exception {
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(10).withNano(0);
        String request = objectMapper.writeValueAsString(Map.of(
                "clientName", "Алексей",
                "barberId", barber.getId(),
                "serviceId", service.getId(),
                "appointmentAt", appointmentAt.toString()
        ));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.clientName", is("Алексей")))
                .andExpect(jsonPath("$.status", is("CREATED")));

        org.assertj.core.api.Assertions.assertThat(bookingRepository.count()).isEqualTo(1);
    }git add src/test/java/ru/lab1pi/barbershop/BarbershopApplicationTests.java

    @Test
    void rejectsSecondBookingForSameBarberAndTime() throws Exception {
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(11).withNano(0);
        String firstRequest = objectMapper.writeValueAsString(Map.of(
                "clientName", "Алексей",
                "barberId", barber.getId(),
                "serviceId", service.getId(),
                "appointmentAt", appointmentAt.toString()
        ));
        String secondRequest = objectMapper.writeValueAsString(Map.of(
                "clientName", "Мария",
                "barberId", barber.getId(),
                "serviceId", service.getId(),
                "appointmentAt", appointmentAt.toString()
        ));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstRequest))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondRequest))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is("Это время уже занято")));

        org.assertj.core.api.Assertions.assertThat(bookingRepository.count()).isEqualTo(1);
    }
}
