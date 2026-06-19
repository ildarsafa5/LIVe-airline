package com.technokratos.agona.repository;

import com.technokratos.agona.enums.BookingStatus;
import com.technokratos.agona.enums.FlightStatus;
import com.technokratos.agona.enums.PassengerCategory;
import com.technokratos.agona.enums.SeatClass;
import com.technokratos.agona.model.*;
import com.technokratos.agona.repository.projection.SeatClassCount;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FlightRepositoryIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private AirportRepository airportRepository;
    @Autowired
    private AircraftRepository aircraftRepository;
    @Autowired
    private FlightRepository flightRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private TicketRepository ticketRepository;

    @Test
    void searchFlightsWithSoldTicketsCountsOnlyActiveTickets() {
        Airport from = airportRepository.save(Airport.builder()
                .city("Kazan")
                .cityEn("Kazan")
                .code("KZN")
                .timezone("Europe/Moscow")
                .build());
        Airport to = airportRepository.save(Airport.builder()
                .city("Moscow")
                .cityEn("Moscow")
                .code("SVO")
                .timezone("Europe/Moscow")
                .build());
        Aircraft aircraft = aircraftRepository.save(Aircraft.builder()
                .model("Airbus A320")
                .economySeats(2)
                .businessSeats(1)
                .build());
        Instant departure = LocalDate.of(2026, 6, 1)
                .atTime(10, 0)
                .atZone(ZoneId.of("Europe/Moscow"))
                .toInstant();
        Flight flight = flightRepository.save(Flight.builder()
                .flightNumber("LA-101")
                .departureAirport(from)
                .arrivalAirport(to)
                .aircraft(aircraft)
                .departureTime(departure)
                .arrivalTime(departure.plus(Duration.ofHours(2)))
                .status(FlightStatus.SCHEDULED)
                .basePriceEconomy(new BigDecimal("100"))
                .basePriceBusiness(new BigDecimal("200"))
                .build());
        Booking pendingBooking = bookingRepository.save(booking(BookingStatus.PENDING));
        Booking cancelledBooking = bookingRepository.save(booking(BookingStatus.CANCELLED));
        ticketRepository.save(ticket(pendingBooking, flight, SeatClass.ECONOMY));
        ticketRepository.save(ticket(cancelledBooking, flight, SeatClass.ECONOMY));
        ticketRepository.flush();

        List<Object[]> rows = flightRepository.searchFlightsWithSoldTickets(
                "KZN",
                "SVO",
                departure.minus(Duration.ofHours(1)),
                departure.plus(Duration.ofHours(1)),
                SeatClass.ECONOMY);
        List<SeatClassCount> counts = ticketRepository.countActiveTicketsByClass(flight.getId());

        assertThat(rows).hasSize(1);
        assertThat(rows.get(0)[0]).isEqualTo(flight);
        assertThat(rows.get(0)[1]).isEqualTo(1L);
        assertThat(counts).singleElement().satisfies(count -> {
            assertThat(count.getSeatClass()).isEqualTo(SeatClass.ECONOMY);
            assertThat(count.getCount()).isEqualTo(1L);
        });
    }

    private static Booking booking(BookingStatus status) {
        return Booking.builder()
                .userEmail("client@test.local")
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plus(Duration.ofMinutes(15)))
                .status(status)
                .totalPrice(new BigDecimal("100"))
                .build();
    }

    private static Ticket ticket(Booking booking, Flight flight, SeatClass seatClass) {
        return Ticket.builder()
                .booking(booking)
                .flight(flight)
                .firstName("Ivan")
                .lastName("Bondarenko")
                .passport("1234567890")
                .passengerCategory(PassengerCategory.ADULT)
                .seatClass(seatClass)
                .price(new BigDecimal("100"))
                .build();
    }
}
