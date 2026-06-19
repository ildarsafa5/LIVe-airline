package com.technokratos.agona.service;

import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.events.FlightCancelledEvent;
import com.technokratos.agona.dtos.events.FlightInfo;
import com.technokratos.agona.dtos.events.FlightRescheduledEvent;
import com.technokratos.agona.dtos.request.FlightCreateRequest;
import com.technokratos.agona.dtos.request.FlightSearchRequest;
import com.technokratos.agona.dtos.request.FlightUpdateRequest;
import com.technokratos.agona.enums.FlightStatus;
import com.technokratos.agona.enums.SeatClass;
import com.technokratos.agona.enums.SeatStatus;
import com.technokratos.agona.exception.*;
import com.technokratos.agona.exceptions.ValidationException;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.*;
import com.technokratos.agona.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FlightService {

    private final FlightRepository flightRepository;
    private final AirportRepository airportRepository;
    private final AircraftRepository aircraftRepository;
    private final AircraftSeatRepository aircraftSeatRepository;
    private final FlightSeatRepository flightSeatRepository;
    private final BookingService bookingService;
    private final BookingRepository bookingRepository;
    private final OutboxWriter outboxWriter;
    private final KafkaTopicsProperties topics;


    public List<Flight> searchFlights(FlightSearchRequest request) {

        if (request.getFrom().equalsIgnoreCase(request.getTo())) {
            throw new ValidationException("From and to airports must differ");
        }

        Airport fromAirport = airportRepository.findByCode(request.getFrom())
                .orElseThrow(() -> new AirportNotFoundException(request.getFrom()));
        Airport toAirport = airportRepository.findByCode(request.getTo())
                .orElseThrow(() -> new AirportNotFoundException(request.getTo()));

        ZoneId departureZone = ZoneId.of(fromAirport.getTimezone());
        Instant dayStart = request.getDate().atStartOfDay(departureZone).toInstant();
        Instant dayEnd = request.getDate().plusDays(1).atStartOfDay(departureZone).toInstant();

        List<Object[]> rows = flightRepository.searchFlightsWithSoldTickets(
                fromAirport.getCode(),
                toAirport.getCode(),
                dayStart,
                dayEnd,
                request.getSeatClass());

        return rows.stream()
                .filter(row -> {
                    Flight flight = (Flight) row[0];
                    int sold = ((Long) row[1]).intValue();
                    int allSeats = request.getSeatClass() == SeatClass.ECONOMY
                            ? flight.getAircraft().getEconomySeats()
                            : flight.getAircraft().getBusinessSeats();
                    return (allSeats - sold) >= request.getPassengers();
                })
                .map(row -> (Flight) row[0])
                .toList();
    }

    public Flight findById(UUID flightId) {
        return flightRepository.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException(flightId.toString()));
    }

    public List<FlightSeat> getFlightSeats(UUID flightId) {
        if (!flightRepository.existsById(flightId)) {
            throw new FlightNotFoundException(flightId.toString());
        }
        return flightSeatRepository.findAllByFlightId(flightId);
    }

    @Transactional
    public Flight create(FlightCreateRequest request) {

        if (request.getDepartureAirportId().equals(request.getArrivalAirportId())) {
            throw new ValidationException("Departure and arrival airports must differ");
        }
        if (!request.getArrivalTime().isAfter(request.getDepartureTime())) {
            throw new ValidationException("Arrival must be after departure");
        }
        if (request.getDepartureTime().toInstant().isBefore(Instant.now())) {
            throw new ValidationException("Departure must be in the future");
        }

        Airport departureAirport = airportRepository.findById(request.getDepartureAirportId())
                .orElseThrow(() -> new AirportNotFoundException(request.getDepartureAirportId().toString()));
        Airport arrivalAirport = airportRepository.findById(request.getArrivalAirportId())
                .orElseThrow(() -> new AirportNotFoundException(request.getArrivalAirportId().toString()));
        Aircraft aircraft = aircraftRepository.findById(request.getAircraftId())
                .orElseThrow(() -> new AircraftNotFoundException(request.getAircraftId().toString()));

        Flight flight = Flight.builder()
                .flightNumber(request.getFlightNumber())
                .departureAirport(departureAirport)
                .arrivalAirport(arrivalAirport)
                .aircraft(aircraft)
                .departureTime(request.getDepartureTime().toInstant())
                .arrivalTime(request.getArrivalTime().toInstant())
                .status(FlightStatus.SCHEDULED)
                .basePriceEconomy(request.getBasePriceEconomy())
                .basePriceBusiness(request.getBasePriceBusiness())
                .build();
        flight = flightRepository.save(flight);

        List<AircraftSeat> aircraftSeats = aircraftSeatRepository.findByAircraftId(aircraft.getId());
        List<FlightSeat> flightSeats = new ArrayList<>();
        for (AircraftSeat seat : aircraftSeats) {
            flightSeats.add(FlightSeat.builder()
                    .flight(flight)
                    .aircraftSeat(seat)
                    .status(SeatStatus.FREE)
                    .price(seat.getExtraPrice())
                    .heldUntil(null)
                    .build());
        }
        flightSeatRepository.saveAll(flightSeats);

        return flight;
    }

    @Transactional
    public Flight update(UUID flightId, FlightUpdateRequest request) {

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException(flightId.toString()));

        if (flight.getStatus() != FlightStatus.SCHEDULED) {
            throw new FlightUnavailableException(flightId.toString());
        }

        Instant newDeparture = request.getDepartureTime() != null
                ? request.getDepartureTime().toInstant()
                : flight.getDepartureTime();
        Instant newArrival = request.getArrivalTime() != null
                ? request.getArrivalTime().toInstant()
                : flight.getArrivalTime();
        Instant oldDeparture = flight.getDepartureTime();
        Instant oldArrival = flight.getArrivalTime();

        if (!newArrival.isAfter(newDeparture)) {
            throw new ValidationException("Arrival must be after departure");
        }

        if (request.getDepartureTime() != null) {
            flight.setDepartureTime(newDeparture);
        }
        if (request.getArrivalTime() != null) {
            flight.setArrivalTime(newArrival);
        }
        if (request.getBasePriceEconomy() != null) {
            flight.setBasePriceEconomy(request.getBasePriceEconomy());
        }
        if (request.getBasePriceBusiness() != null) {
            flight.setBasePriceBusiness(request.getBasePriceBusiness());
        }

        boolean timeChanged = !newArrival.equals(oldArrival) || !newDeparture.equals(oldDeparture);

        if (timeChanged) {
            List<Booking> bookings = bookingRepository.findActiveBookingsByFlightId(flightId);

            for (Booking booking : bookings) {
                FlightRescheduledEvent event = FlightRescheduledEvent.builder()
                        .messageId(UUID.randomUUID())
                        .email(booking.getUserEmail())
                        .bookingId(booking.getId())
                        .flightNumber(flight.getFlightNumber())
                        .departureCity(flight.getDepartureAirport().getCity())
                        .arrivalCity(flight.getArrivalAirport().getCity())
                        .oldDepartureTime(toOffsetDateTime(oldDeparture, flight.getDepartureAirport().getTimezone()))
                        .newDepartureTime(toOffsetDateTime(newDeparture, flight.getDepartureAirport().getTimezone()))
                        .oldArrivalTime(toOffsetDateTime(oldArrival, flight.getArrivalAirport().getTimezone()))
                        .newArrivalTime(toOffsetDateTime(newArrival, flight.getArrivalAirport().getTimezone()))
                        .rescheduledAt(Instant.now())
                        .build();

                outboxWriter.write(
                        topics.getFlightRescheduled(),
                        "flight",
                        flightId.toString(),
                        booking.getUserEmail(),
                        event
                );
            }
        }

        return flight;

    }

    @Transactional
    public Flight cancel(UUID flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException(flightId.toString()));

        if (flight.getStatus() != FlightStatus.SCHEDULED) {
            throw new FlightUnavailableException(flightId.toString());
        }

        flight.setStatus(FlightStatus.CANCELLED);

        FlightInfo flightInfo = FlightInfo.builder()
                .flightNumber(flight.getFlightNumber())
                .departureCity(flight.getDepartureAirport().getCity())
                .arrivalCity(flight.getArrivalAirport().getCity())
                .departureTime(toOffsetDateTime(flight.getDepartureTime(), flight.getDepartureAirport().getTimezone()))
                .arrivalTime(toOffsetDateTime(flight.getArrivalTime(), flight.getArrivalAirport().getTimezone()))
                .build();
        List<Booking> bookings = bookingRepository.findActiveBookingsByFlightId(flightId);
        Instant now = Instant.now();

        for (Booking booking : bookings) {
            bookingService.cancel(booking.getId());

            FlightCancelledEvent event = FlightCancelledEvent.builder()
                    .messageId(UUID.randomUUID())
                    .email(booking.getUserEmail())
                    .bookingId(booking.getId())
                    .flight(flightInfo)
                    .cancelledAt(now)
                    .build();
            outboxWriter.write(
                    topics.getFlightCancelled(),
                    "flight",
                    flight.getId().toString(),
                    booking.getUserEmail(),
                    event
            );
        }

        return flight;
    }

    private OffsetDateTime toOffsetDateTime(Instant instant, String timezone) {
        return instant.atZone(ZoneId.of(timezone)).toOffsetDateTime();
    }



}
