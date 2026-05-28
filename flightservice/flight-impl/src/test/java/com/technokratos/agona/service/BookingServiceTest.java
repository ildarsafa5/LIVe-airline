package com.technokratos.agona.service;

import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.events.PaymentSucceededEvent;
import com.technokratos.agona.dtos.request.BookingCreateRequest;
import com.technokratos.agona.dtos.request.PassengerRequest;
import com.technokratos.agona.enums.*;
import com.technokratos.agona.exception.*;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.*;
import com.technokratos.agona.repository.BookingRepository;
import com.technokratos.agona.repository.FlightRepository;
import com.technokratos.agona.repository.FlightSeatRepository;
import com.technokratos.agona.repository.TicketRepository;
import com.technokratos.agona.repository.projection.SeatClassCount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private FlightRepository flightRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private FlightSeatRepository flightSeatRepository;
    @Mock
    private OutboxWriter outboxWriter;

    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        KafkaTopicsProperties topics = new KafkaTopicsProperties();
        topics.setPaymentRefund("payment-refund");
        topics.setBoardingPassGeneration("boarding-pass-generation");
        topics.setBookingCancelled("booking-cancelled");
        bookingService = new BookingService(flightRepository, bookingRepository, ticketRepository,
                flightSeatRepository, outboxWriter, topics);
        ReflectionTestUtils.setField(bookingService, "pendingTtl", Duration.ofMinutes(15));
    }

    @Test
    void createBuildsPendingBookingWithTicketsAndCalculatedPrice() {
        Flight flight = flight();
        BookingCreateRequest request = BookingCreateRequest.builder()
                .flightId(flight.getId())
                .passengers(List.of(passenger(SeatClass.ECONOMY), passenger(SeatClass.BUSINESS)))
                .build();
        when(flightRepository.findByIdForUpdate(flight.getId())).thenReturn(Optional.of(flight));
        when(ticketRepository.countActiveTicketsByClass(flight.getId())).thenReturn(List.of());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Booking booking = bookingService.create(request, "client@test.local");

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(booking.getTickets()).hasSize(2);
        assertThat(booking.getTotalPrice()).isEqualByComparingTo("330.00");
        assertThat(booking.getExpiresAt()).isAfter(booking.getCreatedAt());
        assertThat(booking.getTickets()).allSatisfy(ticket -> {
            assertThat(ticket.getBooking()).isSameAs(booking);
            assertThat(ticket.getFlight()).isSameAs(flight);
        });
    }

    @Test
    void createRejectsUnavailableFlight() {
        Flight flight = flight();
        flight.setStatus(FlightStatus.CANCELLED);
        when(flightRepository.findByIdForUpdate(flight.getId())).thenReturn(Optional.of(flight));
        BookingCreateRequest request = BookingCreateRequest.builder()
                .flightId(flight.getId())
                .passengers(List.of(passenger(SeatClass.ECONOMY)))
                .build();

        assertThatThrownBy(() -> bookingService.create(request, "client@test.local"))
                .isInstanceOf(FlightUnavailableException.class);
    }

    @Test
    void createRejectsWhenRequestedSeatsAreNotAvailable() {
        Flight flight = flight();
        when(flightRepository.findByIdForUpdate(flight.getId())).thenReturn(Optional.of(flight));
        when(ticketRepository.countActiveTicketsByClass(flight.getId()))
                .thenReturn(List.of(new SeatClassCount(SeatClass.ECONOMY, 9L)));
        BookingCreateRequest request = BookingCreateRequest.builder()
                .flightId(flight.getId())
                .passengers(List.of(passenger(SeatClass.ECONOMY), passenger(SeatClass.ECONOMY)))
                .build();

        assertThatThrownBy(() -> bookingService.create(request, "client@test.local"))
                .isInstanceOf(NotEnoughSeatsException.class);
    }

    @Test
    void selectSeatHoldsFreeSeatAndRecalculatesPrice() {
        Flight flight = flight();
        Booking booking = booking(BookingStatus.PENDING);
        Ticket ticket = ticket(booking, flight, SeatClass.ECONOMY, new BigDecimal("100.00"));
        FlightSeat newSeat = flightSeat(flight, SeatClass.ECONOMY, SeatStatus.FREE, new BigDecimal("25.00"));
        when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.of(ticket));
        when(flightSeatRepository.findByIdForUpdate(newSeat.getId())).thenReturn(Optional.of(newSeat));

        Ticket result = bookingService.selectSeat(ticket.getId(), newSeat.getId());

        assertThat(result.getFlightSeat()).isSameAs(newSeat);
        assertThat(newSeat.getStatus()).isEqualTo(SeatStatus.HELD);
        assertThat(result.getPrice()).isEqualByComparingTo("125.00");
        assertThat(booking.getTotalPrice()).isEqualByComparingTo("125.00");
    }

    @Test
    void selectSeatRejectsSeatClassMismatch() {
        Flight flight = flight();
        Booking booking = booking(BookingStatus.PENDING);
        Ticket ticket = ticket(booking, flight, SeatClass.ECONOMY, new BigDecimal("100.00"));
        FlightSeat businessSeat = flightSeat(flight, SeatClass.BUSINESS, SeatStatus.FREE, BigDecimal.ZERO);
        when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.of(ticket));
        when(flightSeatRepository.findByIdForUpdate(businessSeat.getId())).thenReturn(Optional.of(businessSeat));

        assertThatThrownBy(() -> bookingService.selectSeat(ticket.getId(), businessSeat.getId()))
                .isInstanceOf(InvalidSeatClassException.class);
    }

    @Test
    void confirmBooksHeldSeatsAndPublishesBoardingPassGeneration() {
        Booking booking = booking(BookingStatus.PENDING);
        Flight flight = flight();
        FlightSeat seat = flightSeat(flight, SeatClass.ECONOMY, SeatStatus.HELD, BigDecimal.TEN);
        Ticket ticket = ticket(booking, flight, SeatClass.ECONOMY, new BigDecimal("110.00"));
        ticket.setFlightSeat(seat);
        booking.setTickets(List.of(ticket));
        when(bookingRepository.findByIdWithDetails(booking.getId())).thenReturn(Optional.of(booking));

        bookingService.confirm(PaymentSucceededEvent.builder().orderId(booking.getId()).build());

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(seat.getStatus()).isEqualTo(SeatStatus.BOOKED);
        verify(outboxWriter).write(eq("boarding-pass-generation"), eq("booking"),
                eq(booking.getId().toString()), eq(booking.getUserEmail()), any());
    }

    @Test
    void cancelConfirmedBookingFreesSeatAndPublishesRefund() {
        Booking booking = booking(BookingStatus.CONFIRMED);
        Flight flight = flight();
        FlightSeat seat = flightSeat(flight, SeatClass.ECONOMY, SeatStatus.BOOKED, BigDecimal.TEN);
        Ticket ticket = ticket(booking, flight, SeatClass.ECONOMY, new BigDecimal("110.00"));
        ticket.setFlightSeat(seat);
        booking.setTickets(List.of(ticket));
        when(bookingRepository.findByIdWithDetails(booking.getId())).thenReturn(Optional.of(booking));

        bookingService.cancel(booking.getId());

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(seat.getStatus()).isEqualTo(SeatStatus.FREE);
        verify(outboxWriter).write(eq("payment-refund"), eq("booking"), eq(booking.getId().toString()),
                eq(booking.getUserEmail()), any());
    }

    private static PassengerRequest passenger(SeatClass seatClass) {
        return PassengerRequest.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .passport("1234567890")
                .passengerCategory(PassengerCategory.ADULT)
                .seatClass(seatClass)
                .build();
    }

    private static Flight flight() {
        Aircraft aircraft = Aircraft.builder().economySeats(10).businessSeats(2).build();
        Airport departure = Airport.builder().city("Kazan").code("KZN").timezone("Europe/Moscow").build();
        Airport arrival = Airport.builder().city("Moscow").code("SVO").timezone("Europe/Moscow").build();
        return Flight.builder()
                .id(UUID.randomUUID())
                .flightNumber("LA-100")
                .aircraft(aircraft)
                .departureAirport(departure)
                .arrivalAirport(arrival)
                .departureTime(Instant.now().plus(Duration.ofDays(1)))
                .arrivalTime(Instant.now().plus(Duration.ofDays(1)).plus(Duration.ofHours(2)))
                .status(FlightStatus.SCHEDULED)
                .basePriceEconomy(new BigDecimal("100.00"))
                .basePriceBusiness(new BigDecimal("230.00"))
                .build();
    }

    private static Booking booking(BookingStatus status) {
        return Booking.builder()
                .id(UUID.randomUUID())
                .userEmail("client@test.local")
                .status(status)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plus(Duration.ofMinutes(10)))
                .totalPrice(new BigDecimal("100.00"))
                .build();
    }

    private static Ticket ticket(Booking booking, Flight flight, SeatClass seatClass, BigDecimal price) {
        return Ticket.builder()
                .id(UUID.randomUUID())
                .booking(booking)
                .flight(flight)
                .firstName("Ivan")
                .lastName("Ivanov")
                .passport("1234567890")
                .passengerCategory(PassengerCategory.ADULT)
                .seatClass(seatClass)
                .price(price)
                .build();
    }

    private static FlightSeat flightSeat(Flight flight, SeatClass seatClass, SeatStatus status, BigDecimal price) {
        return FlightSeat.builder()
                .id(UUID.randomUUID())
                .flight(flight)
                .aircraftSeat(AircraftSeat.builder().seatClass(seatClass).seatNumber("1A").build())
                .status(status)
                .price(price)
                .build();
    }
}
