package com.technokratos.agona.service;

import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.request.FlightCreateRequest;
import com.technokratos.agona.dtos.request.FlightSearchRequest;
import com.technokratos.agona.dtos.request.FlightUpdateRequest;
import com.technokratos.agona.enums.BookingStatus;
import com.technokratos.agona.enums.FlightStatus;
import com.technokratos.agona.enums.SeatClass;
import com.technokratos.agona.exception.*;
import com.technokratos.agona.exceptions.ValidationException;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.*;
import com.technokratos.agona.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock private FlightRepository flightRepository;
    @Mock private AirportRepository airportRepository;
    @Mock private AircraftRepository aircraftRepository;
    @Mock private AircraftSeatRepository aircraftSeatRepository;
    @Mock private FlightSeatRepository flightSeatRepository;
    @Mock private BookingService bookingService;
    @Mock private BookingRepository bookingRepository;
    @Mock private OutboxWriter outboxWriter;

    private final KafkaTopicsProperties topics = new KafkaTopicsProperties();

    private FlightService service;

    @BeforeEach
    void setUp() {
        topics.setFlightCancelled("flight-cancelled");
        topics.setFlightRescheduled("flight-rescheduled");
        service = new FlightService(flightRepository, airportRepository, aircraftRepository,
                aircraftSeatRepository, flightSeatRepository, bookingService, bookingRepository,
                outboxWriter, topics);
    }

    @Test
    void searchRejectsSameAirports() {
        FlightSearchRequest req = new FlightSearchRequest();
        req.setFrom("SVO");
        req.setTo("svo");
        req.setDate(LocalDate.now().plusDays(1));
        req.setSeatClass(SeatClass.ECONOMY);
        req.setPassengers(1);

        assertThatThrownBy(() -> service.searchFlights(req))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void searchFiltersByAvailableSeats() {
        Airport from = Airport.builder().code("SVO").timezone("Europe/Moscow").build();
        Airport to = Airport.builder().code("AER").timezone("Europe/Moscow").build();
        Aircraft aircraft = Aircraft.builder().economySeats(10).businessSeats(2).build();
        Flight withSeats = Flight.builder().id(UUID.randomUUID()).aircraft(aircraft).build();
        Flight full = Flight.builder().id(UUID.randomUUID()).aircraft(aircraft).build();

        when(airportRepository.findByCode("SVO")).thenReturn(Optional.of(from));
        when(airportRepository.findByCode("AER")).thenReturn(Optional.of(to));
        when(flightRepository.searchFlightsWithSoldTickets(eq("SVO"), eq("AER"), any(), any(), eq(SeatClass.ECONOMY)))
                .thenReturn(List.of(
                        new Object[]{withSeats, 5L},  // 10-5 = 5 free
                        new Object[]{full, 10L}        // 10-10 = 0 free
                ));

        FlightSearchRequest req = new FlightSearchRequest();
        req.setFrom("SVO");
        req.setTo("AER");
        req.setDate(LocalDate.of(2026, 7, 10));
        req.setSeatClass(SeatClass.ECONOMY);
        req.setPassengers(3);

        List<Flight> result = service.searchFlights(req);

        assertThat(result).containsExactly(withSeats);
    }

    @Test
    void searchFailsOnUnknownDepartureAirport() {
        when(airportRepository.findByCode("XXX")).thenReturn(Optional.empty());
        FlightSearchRequest req = new FlightSearchRequest();
        req.setFrom("XXX");
        req.setTo("SVO");
        req.setDate(LocalDate.now().plusDays(1));
        req.setSeatClass(SeatClass.ECONOMY);
        req.setPassengers(1);

        assertThatThrownBy(() -> service.searchFlights(req))
                .isInstanceOf(AirportNotFoundException.class);
    }

    @Test
    void findByIdReturnsFlight() {
        UUID id = UUID.randomUUID();
        Flight flight = Flight.builder().id(id).build();
        when(flightRepository.findById(id)).thenReturn(Optional.of(flight));

        assertThat(service.findById(id)).isSameAs(flight);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(flightRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(FlightNotFoundException.class);
    }

    @Test
    void getFlightSeatsReturnsList() {
        UUID id = UUID.randomUUID();
        FlightSeat s1 = FlightSeat.builder().id(UUID.randomUUID()).build();
        when(flightRepository.existsById(id)).thenReturn(true);
        when(flightSeatRepository.findAllByFlightId(id)).thenReturn(List.of(s1));

        assertThat(service.getFlightSeats(id)).containsExactly(s1);
    }

    @Test
    void getFlightSeatsThrowsWhenFlightMissing() {
        UUID id = UUID.randomUUID();
        when(flightRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.getFlightSeats(id))
                .isInstanceOf(FlightNotFoundException.class);
    }

    @Test
    void createBuildsFlightAndFlightSeats() {
        UUID depId = UUID.randomUUID(), arrId = UUID.randomUUID(), aircraftId = UUID.randomUUID();
        Airport dep = Airport.builder().id(depId).code("SVO").timezone("Europe/Moscow").build();
        Airport arr = Airport.builder().id(arrId).code("AER").timezone("Europe/Moscow").build();
        Aircraft aircraft = Aircraft.builder().id(aircraftId).economySeats(2).businessSeats(1).build();
        AircraftSeat s1 = AircraftSeat.builder().seatClass(SeatClass.ECONOMY).extraPrice(BigDecimal.ZERO).build();
        AircraftSeat s2 = AircraftSeat.builder().seatClass(SeatClass.BUSINESS).extraPrice(new BigDecimal("100")).build();

        when(airportRepository.findById(depId)).thenReturn(Optional.of(dep));
        when(airportRepository.findById(arrId)).thenReturn(Optional.of(arr));
        when(aircraftRepository.findById(aircraftId)).thenReturn(Optional.of(aircraft));
        when(aircraftSeatRepository.findByAircraftId(aircraftId)).thenReturn(List.of(s1, s2));
        when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> {
            Flight f = inv.getArgument(0); f.setId(UUID.randomUUID()); return f;
        });

        FlightCreateRequest req = new FlightCreateRequest();
        req.setDepartureAirportId(depId);
        req.setArrivalAirportId(arrId);
        req.setAircraftId(aircraftId);
        req.setFlightNumber("LV 100");
        req.setDepartureTime(OffsetDateTime.now().plusDays(1));
        req.setArrivalTime(OffsetDateTime.now().plusDays(1).plusHours(2));
        req.setBasePriceEconomy(new BigDecimal("4000"));
        req.setBasePriceBusiness(new BigDecimal("12000"));

        Flight result = service.create(req);

        assertThat(result.getFlightNumber()).isEqualTo("LV 100");
        assertThat(result.getStatus()).isEqualTo(FlightStatus.SCHEDULED);
        verify(flightSeatRepository).saveAll(argThat((List<FlightSeat> list) -> list.size() == 2));
    }

    @Test
    void createRejectsSameAirports() {
        UUID id = UUID.randomUUID();
        FlightCreateRequest req = new FlightCreateRequest();
        req.setDepartureAirportId(id);
        req.setArrivalAirportId(id);
        req.setDepartureTime(OffsetDateTime.now().plusDays(1));
        req.setArrivalTime(OffsetDateTime.now().plusDays(1).plusHours(2));

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("must differ");
    }

    @Test
    void createRejectsArrivalBeforeDeparture() {
        FlightCreateRequest req = new FlightCreateRequest();
        req.setDepartureAirportId(UUID.randomUUID());
        req.setArrivalAirportId(UUID.randomUUID());
        req.setDepartureTime(OffsetDateTime.now().plusDays(1).plusHours(3));
        req.setArrivalTime(OffsetDateTime.now().plusDays(1));

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Arrival must be after departure");
    }

    @Test
    void createRejectsPastDeparture() {
        FlightCreateRequest req = new FlightCreateRequest();
        req.setDepartureAirportId(UUID.randomUUID());
        req.setArrivalAirportId(UUID.randomUUID());
        req.setDepartureTime(OffsetDateTime.now().minusDays(1));
        req.setArrivalTime(OffsetDateTime.now().minusDays(1).plusHours(2));

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("future");
    }

    @Test
    void updatePublishesRescheduledEventOnTimeChange() {
        UUID flightId = UUID.randomUUID();
        Airport dep = Airport.builder().code("SVO").city("Москва").timezone("Europe/Moscow").build();
        Airport arr = Airport.builder().code("AER").city("Сочи").timezone("Europe/Moscow").build();
        Instant oldDep = Instant.now().plusSeconds(86400);
        Flight flight = Flight.builder()
                .id(flightId).flightNumber("LV 100")
                .departureAirport(dep).arrivalAirport(arr)
                .departureTime(oldDep)
                .arrivalTime(oldDep.plusSeconds(7200))
                .status(FlightStatus.SCHEDULED).build();
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        Booking booking = Booking.builder().id(UUID.randomUUID()).userEmail("u@x.ru")
                .status(BookingStatus.CONFIRMED).build();
        when(bookingRepository.findActiveBookingsByFlightId(flightId)).thenReturn(List.of(booking));

        FlightUpdateRequest req = new FlightUpdateRequest();
        OffsetDateTime newDep = oldDep.plusSeconds(3600).atZone(ZoneId.of("Europe/Moscow")).toOffsetDateTime();
        OffsetDateTime newArr = newDep.plusHours(2);
        req.setDepartureTime(newDep);
        req.setArrivalTime(newArr);
        req.setBasePriceEconomy(new BigDecimal("5000"));

        Flight result = service.update(flightId, req);

        assertThat(result.getDepartureTime()).isEqualTo(newDep.toInstant());
        assertThat(result.getBasePriceEconomy()).isEqualByComparingTo("5000");
        verify(outboxWriter).write(eq("flight-rescheduled"), eq("flight"), eq(flightId.toString()), eq("u@x.ru"), any());
    }

    @Test
    void updateSkipsEventWhenTimeUnchanged() {
        UUID flightId = UUID.randomUUID();
        Airport dep = Airport.builder().code("SVO").timezone("Europe/Moscow").build();
        Airport arr = Airport.builder().code("AER").timezone("Europe/Moscow").build();
        Flight flight = Flight.builder()
                .id(flightId).flightNumber("LV 100")
                .departureAirport(dep).arrivalAirport(arr)
                .departureTime(Instant.now().plusSeconds(86400))
                .arrivalTime(Instant.now().plusSeconds(86400 + 7200))
                .status(FlightStatus.SCHEDULED).build();
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        FlightUpdateRequest req = new FlightUpdateRequest();
        req.setBasePriceEconomy(new BigDecimal("4500"));

        service.update(flightId, req);

        verify(outboxWriter, never()).write(any(), any(), any(), any(), any());
    }

    @Test
    void updateRejectsNonScheduledFlight() {
        UUID flightId = UUID.randomUUID();
        Flight flight = Flight.builder().id(flightId).status(FlightStatus.CANCELLED).build();
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        assertThatThrownBy(() -> service.update(flightId, new FlightUpdateRequest()))
                .isInstanceOf(FlightUnavailableException.class);
    }

    @Test
    void cancelMarksCancelledAndCancelsActiveBookings() {
        UUID flightId = UUID.randomUUID();
        Airport dep = Airport.builder().code("SVO").city("Москва").timezone("Europe/Moscow").build();
        Airport arr = Airport.builder().code("AER").city("Сочи").timezone("Europe/Moscow").build();
        Flight flight = Flight.builder()
                .id(flightId).flightNumber("LV 100")
                .departureAirport(dep).arrivalAirport(arr)
                .departureTime(Instant.now().plusSeconds(86400))
                .arrivalTime(Instant.now().plusSeconds(86400 + 7200))
                .status(FlightStatus.SCHEDULED).build();
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        Booking b1 = Booking.builder().id(UUID.randomUUID()).userEmail("a@x.ru").status(BookingStatus.CONFIRMED).build();
        Booking b2 = Booking.builder().id(UUID.randomUUID()).userEmail("b@x.ru").status(BookingStatus.PENDING).build();
        when(bookingRepository.findActiveBookingsByFlightId(flightId)).thenReturn(List.of(b1, b2));

        Flight result = service.cancel(flightId);

        assertThat(result.getStatus()).isEqualTo(FlightStatus.CANCELLED);
        verify(bookingService).cancel(b1.getId());
        verify(bookingService).cancel(b2.getId());
        verify(outboxWriter, times(2)).write(eq("flight-cancelled"), eq("flight"), eq(flightId.toString()), any(), any());
    }

    @Test
    void cancelRejectsNonScheduled() {
        UUID flightId = UUID.randomUUID();
        Flight flight = Flight.builder().id(flightId).status(FlightStatus.COMPLETED).build();
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        assertThatThrownBy(() -> service.cancel(flightId))
                .isInstanceOf(FlightUnavailableException.class);
    }
}
