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
import java.time.LocalDate;
import java.util.Map;

import ru.lab1pi.barbershop.domain.Barber;
import ru.lab1pi.barbershop.domain.Service;
import ru.lab1pi.barbershop.repository.BarberRepository;
import ru.lab1pi.barbershop.repository.BookingRepository;
import ru.lab1pi.barbershop.repository.ServiceRepository;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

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
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clientName", is("Алексей")))
                .andExpect(jsonPath("$.status", is("CREATED")));

        org.assertj.core.api.Assertions.assertThat(bookingRepository.count()).isEqualTo(1);
    }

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

    @Test
    void returnsOnlyFreeSlotsForBarberAndDate() throws Exception {
        LocalDateTime bookedAt = LocalDateTime.of(2030, 1, 20, 10, 0);
        String request = objectMapper.writeValueAsString(Map.of(
                "clientName", "Алексей",
                "barberId", barber.getId(),
                "serviceId", service.getId(),
                "appointmentAt", bookedAt.toString()
        ));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/barbers/{barberId}/slots", barber.getId())
                        .param("date", LocalDate.of(2030, 1, 20).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasItem("2030-01-20T09:00:00")))
                .andExpect(jsonPath("$", not(hasItem("2030-01-20T10:00:00"))));
    }

    @Test
    void rejectsPastDateWhenLoadingSlots() throws Exception {
        mockMvc.perform(get("/api/barbers/{barberId}/slots", barber.getId())
                        .param("date", "2020-01-20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Нельзя выбрать дату в прошлом")));
    }
}
