package com.technokratos.agona.service;

import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.events.*;
import com.technokratos.agona.dtos.request.BookingCreateRequest;
import com.technokratos.agona.dtos.request.PassengerRequest;
import com.technokratos.agona.enums.*;
import com.technokratos.agona.exception.*;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.Booking;
import com.technokratos.agona.model.Flight;
import com.technokratos.agona.model.FlightSeat;
import com.technokratos.agona.model.Ticket;
import com.technokratos.agona.repository.FlightSeatRepository;
import com.technokratos.agona.repository.projection.SeatClassCount;
import com.technokratos.agona.repository.BookingRepository;
import com.technokratos.agona.repository.FlightRepository;
import com.technokratos.agona.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingService {

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final FlightSeatRepository flightSeatRepository;
    private final OutboxWriter outboxWriter;
    private final KafkaTopicsProperties topics;

    @Value("${booking.pending-ttl}")
    private Duration pendingTtl;

    @Transactional
    public Booking create(BookingCreateRequest request, String email) {
        Flight flight = flightRepository.findByIdForUpdate(request.getFlightId())
                .orElseThrow(() -> new FlightNotFoundException(request.getFlightId().toString()));

        if (flight.getStatus() != FlightStatus.SCHEDULED) {
            throw new FlightUnavailableException(request.getFlightId().toString());
        }
        validateSeatsAvailable(flight, request.getPassengers());

        Instant now = Instant.now();
        Booking booking = Booking.builder()
                .userEmail(email)
                .status(BookingStatus.PENDING)
                .createdAt(now)
                .expiresAt(now.plus(pendingTtl))
                .totalPrice(BigDecimal.ZERO)
                .build();

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<Ticket> tickets = new ArrayList<>();

        for (PassengerRequest p : request.getPassengers()) {
            BigDecimal price = calculatePrice(flight, p);
            tickets.add(Ticket.builder()
                    .booking(booking)
                    .flight(flight)
                    .firstName(p.getFirstName())
                    .lastName(p.getLastName())
                    .middleName(p.getMiddleName())
                    .passport(p.getPassport())
                    .passengerCategory(p.getPassengerCategory())
                    .seatClass(p.getSeatClass())
                    .price(price)
                    .build());
            totalPrice = totalPrice.add(price);
        }
        booking.setTotalPrice(totalPrice);
        booking.setTickets(tickets);
        return bookingRepository.save(booking);
    }

    private void validateSeatsAvailable(Flight flight, List<PassengerRequest> passengers) {
        Map<SeatClass, Long> requested = passengers.stream()
                .collect(Collectors.groupingBy(PassengerRequest::getSeatClass, Collectors.counting()));

        Map<SeatClass, Long> taken = ticketRepository.countActiveTicketsByClass(flight.getId()).stream()
                .collect(Collectors.toMap(SeatClassCount::getSeatClass, SeatClassCount::getCount));

        long economyAvailable = flight.getAircraft().getEconomySeats() - taken.getOrDefault(SeatClass.ECONOMY, 0L);
        long businessAvailable = flight.getAircraft().getBusinessSeats() - taken.getOrDefault(SeatClass.BUSINESS, 0L);

        if (requested.getOrDefault(SeatClass.ECONOMY, 0L) > economyAvailable) {
            throw new NotEnoughSeatsException(SeatClass.ECONOMY, requested.get(SeatClass.ECONOMY), economyAvailable);
        }
        if (requested.getOrDefault(SeatClass.BUSINESS, 0L) > businessAvailable) {
            throw new NotEnoughSeatsException(SeatClass.BUSINESS, requested.get(SeatClass.BUSINESS), businessAvailable);
        }
    }

    private BigDecimal calculatePrice(Flight flight, PassengerRequest p) {
        BigDecimal classPrice = switch (p.getSeatClass()) {
            case ECONOMY -> flight.getBasePriceEconomy();
            case BUSINESS -> flight.getBasePriceBusiness();
        };
        return classPrice
                .multiply(p.getPassengerCategory().getPriceCoefficient())
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public Ticket selectSeat(UUID ticketId, UUID flightSeatId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        Booking booking = ticket.getBooking();

        if (booking.getStatus() != BookingStatus.PENDING
                || (booking.getExpiresAt() != null && booking.getExpiresAt().isBefore(Instant.now()))) {
            throw new BookingNotModifiableException(booking.getId(), booking.getStatus());
        }

        FlightSeat newSeat = flightSeatRepository.findByIdForUpdate(flightSeatId)
                .orElseThrow(() -> new FlightSeatNotFoundException(flightSeatId.toString()));
        FlightSeat oldSeat = ticket.getFlightSeat();

        if (!newSeat.getFlight().getId().equals(ticket.getFlight().getId())) {
            throw new TicketNotInBookingException(ticketId, booking.getId());
        }

        SeatClass seatClass = newSeat.getAircraftSeat().getSeatClass();
        if (seatClass != ticket.getSeatClass()) {
            throw new InvalidSeatClassException(seatClass, ticket.getSeatClass());
        }

        if (newSeat.getStatus() != SeatStatus.FREE) {
            throw new SeatNotAvailableException(flightSeatId);
        }

        BigDecimal oldExtraPrice = BigDecimal.ZERO;
        if (oldSeat != null) {
            oldSeat.setStatus(SeatStatus.FREE);
            oldExtraPrice = oldSeat.getPrice();
        }

        BigDecimal newExtraPrice = newSeat.getPrice();
        newSeat.setStatus(SeatStatus.HELD);

        ticket.setFlightSeat(newSeat);
        ticket.setPrice(ticket.getPrice().subtract(oldExtraPrice).add(newExtraPrice));
        booking.setTotalPrice(booking.getTotalPrice().subtract(oldExtraPrice).add(newExtraPrice));

        return ticket;
    }

    @Transactional
    public Ticket deselectSeat(UUID ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        Booking booking = ticket.getBooking();

        if (booking.getStatus() != BookingStatus.PENDING
                || (booking.getExpiresAt() != null && booking.getExpiresAt().isBefore(Instant.now()))) {
            throw new BookingNotModifiableException(booking.getId(), booking.getStatus());
        }

        FlightSeat seat = ticket.getFlightSeat();
        if (seat == null) {
            return ticket;
        }

        BigDecimal extraPrice = seat.getPrice();
        seat.setStatus(SeatStatus.FREE);
        ticket.setFlightSeat(null);
        ticket.setPrice(ticket.getPrice().subtract(extraPrice));
        booking.setTotalPrice(booking.getTotalPrice().subtract(extraPrice));

        return ticket;
    }

    @Transactional
    public Booking cancel(UUID bookingId) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId.toString()));
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingNotModifiableException(booking.getId(), booking.getStatus());
        }

        boolean wasConfirmed = booking.getStatus() == BookingStatus.CONFIRMED;

        for (Ticket ticket : booking.getTickets()) {
            FlightSeat seat = ticket.getFlightSeat();
            if (seat != null) {
                seat.setStatus(SeatStatus.FREE);
            }
        }
        booking.setStatus(BookingStatus.CANCELLED);

        if (wasConfirmed) {
            publishBookingCancelled(booking);
            publishPaymentRefundRequested(booking);
        }
        return booking;
    }
    private void publishPaymentRefundRequested(Booking booking) {
        PaymentRefundEvent event = PaymentRefundEvent.builder()
                .orderId(booking.getId())
                .orderType(OrderType.BOOKING)
                .build();

        outboxWriter.write(
                topics.getPaymentRefund(),
                "booking",
                booking.getId().toString(),
                booking.getUserEmail(),
                event
        );
    }

    private void publishBookingCancelled(Booking booking) {
        Flight flight = booking.getTickets().get(0).getFlight();

        FlightInfo flightInfo = FlightInfo.builder()
                .flightNumber(flight.getFlightNumber())
                .departureCity(flight.getDepartureAirport().getCity())
                .arrivalCity(flight.getArrivalAirport().getCity())
                .departureTime(toOffsetDateTime(flight.getDepartureTime(), flight.getDepartureAirport().getTimezone()))
                .arrivalTime(toOffsetDateTime(flight.getArrivalTime(), flight.getArrivalAirport().getTimezone()))
                .build();

        BookingCancelledEvent event = BookingCancelledEvent.builder()
                .messageId(UUID.randomUUID())
                .bookingId(booking.getId())
                .flight(flightInfo)
                .email(booking.getUserEmail())
                .cancelledAt(Instant.now())
                .build();

        outboxWriter.write(
                topics.getBookingCancelled(),
                "booking",
                booking.getId().toString(),
                booking.getUserEmail(),
                event
        );
    }

    public Booking getById(UUID id) {
        return bookingRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new BookingNotFoundException(id.toString()));
    }

    public List<Booking> getMyBookings(String userEmail) {
        return bookingRepository.findByUserEmailOrderByCreatedAtDesc(userEmail);
    }

    private OffsetDateTime toOffsetDateTime(Instant instant, String timezone) {
        return instant.atZone(ZoneId.of(timezone)).toOffsetDateTime();
    }

    @Transactional
    public void confirm(PaymentSucceededEvent event) {
        Booking booking = bookingRepository.findByIdWithDetails(event.getOrderId())
                .orElseThrow(() -> new BookingNotFoundException(event.getOrderId().toString()));
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return;
        }
        if (booking.getStatus() != BookingStatus.PENDING) {
            publishPaymentRefundRequested(booking);
            return;
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        for (Ticket ticket : booking.getTickets()) {
            if (ticket.getFlightSeat() != null) {
                ticket.getFlightSeat().setStatus(SeatStatus.BOOKED);
            }
        }

        BoardingPassGenerationEvent nextEvent = BoardingPassGenerationEvent.builder()
                        .bookingId(booking.getId())
                        .build();

        outboxWriter.write(
                topics.getBoardingPassGeneration(),
                "booking",
                booking.getId().toString(),
                booking.getUserEmail(),
                nextEvent
        );
    }
}
