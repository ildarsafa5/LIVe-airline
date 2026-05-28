package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.AircraftResponse;
import com.technokratos.agona.dtos.response.AirportResponse;
import com.technokratos.agona.dtos.response.BookingResponse;
import com.technokratos.agona.dtos.response.FlightResponse;
import com.technokratos.agona.dtos.response.FlightSearchResponse;
import com.technokratos.agona.dtos.response.FlightSeatResponse;
import com.technokratos.agona.dtos.response.TicketResponse;
import com.technokratos.agona.enums.BookingStatus;
import com.technokratos.agona.enums.FlightStatus;
import com.technokratos.agona.enums.PassengerCategory;
import com.technokratos.agona.enums.SeatClass;
import com.technokratos.agona.enums.SeatStatus;
import com.technokratos.agona.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class FlightMappersTest {

    private final AirportMapper airportMapper = new AirportMapperImpl();
    private final AircraftMapper aircraftMapper = new AircraftMapperImpl();
    private final FlightSeatMapper flightSeatMapper = new FlightSeatMapperImpl();
    private final TicketMapper ticketMapper = new TicketMapper();
    private final BookingMapper bookingMapper = new BookingMapper(ticketMapper);
    private final FlightMapper flightMapper = new FlightMapper();

    private Airport airport(String code, String city, String tz) {
        return Airport.builder().id(UUID.randomUUID()).code(code).city(city).cityEn(city).timezone(tz).build();
    }

    private Aircraft aircraft() {
        return Aircraft.builder().id(UUID.randomUUID()).model("A320").economySeats(10).businessSeats(2).build();
    }

    private Flight flight() {
        Instant dep = LocalDate.of(2026, 7, 1).atStartOfDay(ZoneId.of("Europe/Moscow")).toInstant();
        return Flight.builder()
                .id(UUID.randomUUID())
                .flightNumber("LA-200")
                .departureAirport(airport("KZN", "Kazan", "Europe/Moscow"))
                .arrivalAirport(airport("SVO", "Moscow", "Europe/Moscow"))
                .aircraft(aircraft())
                .departureTime(dep)
                .arrivalTime(dep.plusSeconds(7200))
                .status(FlightStatus.SCHEDULED)
                .basePriceEconomy(new BigDecimal("100.00"))
                .basePriceBusiness(new BigDecimal("300.00"))
                .build();
    }

    @Test
    void airportMapper_mapsAllFields() {
        Airport a = airport("LED", "SPb", "Europe/Moscow");
        AirportResponse r = airportMapper.toResponse(a);
        assertThat(r.getCode()).isEqualTo("LED");
        assertThat(r.getCity()).isEqualTo("SPb");
        assertThat(r.getTimezone()).isEqualTo("Europe/Moscow");
        assertThat(airportMapper.toResponse(null)).isNull();
    }

    @Test
    void aircraftMapper_mapsAllFields() {
        Aircraft a = aircraft();
        AircraftResponse r = aircraftMapper.toResponse(a);
        assertThat(r.getModel()).isEqualTo("A320");
        assertThat(r.getEconomySeats()).isEqualTo(10);
        assertThat(r.getBusinessSeats()).isEqualTo(2);
        assertThat(aircraftMapper.toResponse(null)).isNull();
    }

    @Test
    void flightSeatMapper_mapsSeatNumberAndClass() {
        AircraftSeat seat = AircraftSeat.builder()
                .id(UUID.randomUUID())
                .seatNumber("12A")
                .seatClass(SeatClass.ECONOMY)
                .extraPrice(BigDecimal.ZERO)
                .build();
        FlightSeat fs = FlightSeat.builder()
                .id(UUID.randomUUID())
                .aircraftSeat(seat)
                .status(SeatStatus.FREE)
                .price(new BigDecimal("150.00"))
                .build();

        FlightSeatResponse r = flightSeatMapper.toResponse(fs);
        assertThat(r.getSeatNumber()).isEqualTo("12A");
        assertThat(r.getSeatClass()).isEqualTo(SeatClass.ECONOMY);
        assertThat(r.getStatus()).isEqualTo(SeatStatus.FREE);
        assertThat(r.getPrice()).isEqualByComparingTo("150.00");
        assertThat(flightSeatMapper.toResponse(null)).isNull();
    }

    @Test
    void flightMapper_toResponseHasDurationAndZoned() {
        Flight f = flight();
        FlightResponse r = flightMapper.toResponse(f);
        assertThat(r.getFlightNumber()).isEqualTo("LA-200");
        assertThat(r.getFromCode()).isEqualTo("KZN");
        assertThat(r.getToCode()).isEqualTo("SVO");
        assertThat(r.getDurationMinutes()).isEqualTo(120);
        assertThat(r.getAircraftModel()).isEqualTo("A320");
        assertThat(r.getStatus()).isEqualTo(FlightStatus.SCHEDULED);
        assertThat(r.getDepartureTime().getOffset().getTotalSeconds()).isEqualTo(3 * 3600);
    }

    @Test
    void flightMapper_toSearchResponseAppliesEconomyPrice() {
        Flight f = flight();
        FlightSearchResponse r = flightMapper.toSearchResponse(f, SeatClass.ECONOMY, 2);
        assertThat(r.getPrice()).isEqualByComparingTo("200.00");
        assertThat(r.getBasePriceEconomy()).isEqualByComparingTo("100.00");
    }

    @Test
    void flightMapper_toSearchResponseAppliesBusinessPrice() {
        Flight f = flight();
        FlightSearchResponse r = flightMapper.toSearchResponse(f, SeatClass.BUSINESS, 3);
        assertThat(r.getPrice()).isEqualByComparingTo("900.00");
    }

    @Test
    void ticketMapper_includesSeatNumberWhenPresent() {
        Flight f = flight();
        AircraftSeat seat = AircraftSeat.builder().seatNumber("5C").seatClass(SeatClass.ECONOMY).extraPrice(BigDecimal.ZERO).build();
        FlightSeat fs = FlightSeat.builder().aircraftSeat(seat).status(SeatStatus.BOOKED).price(BigDecimal.TEN).build();
        Ticket t = Ticket.builder()
                .id(UUID.randomUUID())
                .flight(f)
                .firstName("Ivan")
                .lastName("Ivanov")
                .passport("1234567890")
                .passengerCategory(PassengerCategory.ADULT)
                .seatClass(SeatClass.ECONOMY)
                .price(new BigDecimal("100.00"))
                .flightSeat(fs)
                .build();

        TicketResponse r = ticketMapper.toResponse(t);
        assertThat(r.getSeatNumber()).isEqualTo("5C");
        assertThat(r.getFirstName()).isEqualTo("Ivan");
        assertThat(r.getFlightNumber()).isEqualTo("LA-200");
    }

    @Test
    void ticketMapper_seatNumberNullWhenNoSeat() {
        Flight f = flight();
        Ticket t = Ticket.builder()
                .id(UUID.randomUUID())
                .flight(f)
                .firstName("A").lastName("B").passport("000")
                .passengerCategory(PassengerCategory.CHILD)
                .seatClass(SeatClass.BUSINESS)
                .price(BigDecimal.ONE)
                .build();
        TicketResponse r = ticketMapper.toResponse(t);
        assertThat(r.getSeatNumber()).isNull();
    }

    @Test
    void bookingMapper_mapsTickets() {
        Flight f = flight();
        Ticket t = Ticket.builder().id(UUID.randomUUID()).flight(f)
                .firstName("A").lastName("B").passport("p")
                .passengerCategory(PassengerCategory.ADULT)
                .seatClass(SeatClass.ECONOMY)
                .price(BigDecimal.ONE).build();
        Booking b = Booking.builder()
                .id(UUID.randomUUID())
                .userEmail("u@x.ru")
                .status(BookingStatus.CONFIRMED)
                .totalPrice(new BigDecimal("100.00"))
                .createdAt(Instant.parse("2026-01-01T00:00:00Z"))
                .tickets(List.of(t))
                .build();

        BookingResponse r = bookingMapper.toResponse(b);
        assertThat(r.getUserEmail()).isEqualTo("u@x.ru");
        assertThat(r.getBookingStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(r.getTickets()).hasSize(1);
        assertThat(r.getCreatedAt()).isNotNull();
    }

    @Test
    void bookingMapper_nullCreatedAtStaysNull() {
        Flight f = flight();
        Booking b = Booking.builder()
                .id(UUID.randomUUID())
                .userEmail("u@x.ru")
                .status(BookingStatus.PENDING)
                .totalPrice(BigDecimal.ZERO)
                .tickets(List.of())
                .build();
        BookingResponse r = bookingMapper.toResponse(b);
        assertThat(r.getCreatedAt()).isNull();
        assertThat(r.getTickets()).isEmpty();
    }
}
