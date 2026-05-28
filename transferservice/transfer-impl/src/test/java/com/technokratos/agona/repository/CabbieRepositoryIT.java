package com.technokratos.agona.repository;

import com.technokratos.agona.enums.*;
import com.technokratos.agona.model.Cabbie;
import com.technokratos.agona.model.Car;
import com.technokratos.agona.model.TransferOrder;
import com.technokratos.agona.model.WorkingHours;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Limit;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CabbieRepositoryIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private CabbieRepository cabbieRepository;
    @Autowired
    private CarRepository carRepository;
    @Autowired
    private WorkingHoursRepository workingHoursRepository;
    @Autowired
    private TransferOrderRepository transferOrderRepository;

    @Test
    void findBestAvailableIgnoresBusyCabbiesAndReturnsFreeActiveCabbie() {
        Cabbie busy = saveCabbie("Busy", "Kazan", CarClass.COMFORT);
        Cabbie free = saveCabbie("Free", "Kazan", CarClass.COMFORT);
        Instant scheduledAt = Instant.parse("2026-06-01T09:00:00Z");
        transferOrderRepository.save(TransferOrder.builder()
                .clientAccountId(UUID.randomUUID())
                .userEmail("client@test.local")
                .bookingId(UUID.randomUUID())
                .cabbie(busy)
                .car(busy.getCar())
                .direction(TransferDirection.TO_AIRPORT)
                .address("Main street, 1")
                .city("Kazan")
                .airportCode("KZN")
                .scheduledOffset("+03:00")
                .carClass(CarClass.COMFORT)
                .scheduledAt(scheduledAt)
                .price(new BigDecimal("500.00"))
                .status(TransferStatus.CONFIRMED)
                .build());
        transferOrderRepository.flush();

        Optional<Cabbie> result = cabbieRepository.findBestAvailable(
                "Kazan",
                CarClass.COMFORT,
                Day.MONDAY,
                LocalTime.NOON,
                scheduledAt.minusSeconds(3600),
                scheduledAt.plusSeconds(3600),
                Limit.of(1));

        assertThat(result).contains(free);
    }

    private Cabbie saveCabbie(String firstName, String city, CarClass carClass) {
        Cabbie cabbie = cabbieRepository.save(Cabbie.builder()
                .id(UUID.randomUUID())
                .firstName(firstName)
                .lastName("Driver")
                .phone("+79999999999")
                .city(city)
                .price(new BigDecimal("500.00"))
                .status(CabbieStatus.ACTIVE)
                .createdAt(Instant.now())
                .build());
        Car car = carRepository.save(Car.builder()
                .cabbie(cabbie)
                .carClass(carClass)
                .model("Kia")
                .plateNumber(firstName + "001")
                .createdAt(Instant.now())
                .build());
        cabbie.setCar(car);
        workingHoursRepository.save(WorkingHours.builder()
                .cabbie(cabbie)
                .dayOfWeek(Day.MONDAY)
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(20, 0))
                .createdAt(Instant.now())
                .build());
        return cabbie;
    }
}
