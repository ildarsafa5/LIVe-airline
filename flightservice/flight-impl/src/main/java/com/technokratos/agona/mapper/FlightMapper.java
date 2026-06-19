package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.FlightResponse;
import com.technokratos.agona.dtos.response.FlightSearchResponse;
import com.technokratos.agona.enums.SeatClass;
import com.technokratos.agona.model.Flight;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.ZoneId;

@Component
public class FlightMapper {

    public FlightSearchResponse toSearchResponse(Flight flight, SeatClass seatClass, int passangers) {

        ZoneId fromZone = ZoneId.of(flight.getDepartureAirport().getTimezone());
        ZoneId toZone = ZoneId.of(flight.getArrivalAirport().getTimezone());

        BigDecimal basePrice = seatClass == SeatClass.ECONOMY
                ? flight.getBasePriceEconomy()
                : flight.getBasePriceBusiness();

        BigDecimal totalPrice = basePrice.multiply(new BigDecimal(passangers));

        int duration = (int) Duration.between(flight.getDepartureTime(), flight.getArrivalTime()).toMinutes();
        return FlightSearchResponse.builder()
                .id(flight.getId())
                .flightNumber(flight.getFlightNumber())
                .fromCode(flight.getDepartureAirport().getCode())
                .fromCity(flight.getDepartureAirport().getCity())
                .toCode(flight.getArrivalAirport().getCode())
                .toCity(flight.getArrivalAirport().getCity())
                .departureTime(flight.getDepartureTime().atZone(fromZone).toOffsetDateTime())
                .arrivalTime(flight.getArrivalTime().atZone(toZone).toOffsetDateTime())
                .durationMinutes(duration)
                .aircraftModel(flight.getAircraft().getModel())
                .basePriceEconomy(flight.getBasePriceEconomy())
                .basePriceBusiness(flight.getBasePriceBusiness())
                .price(totalPrice)
                .build();
    }

    public FlightResponse toResponse(Flight flight) {
        ZoneId fromZone = ZoneId.of(flight.getDepartureAirport().getTimezone());
        ZoneId toZone = ZoneId.of(flight.getArrivalAirport().getTimezone());

        int duration = (int) Duration.between(flight.getDepartureTime(), flight.getArrivalTime()).toMinutes();
        return FlightResponse.builder()
                .id(flight.getId())
                .flightNumber(flight.getFlightNumber())
                .fromCode(flight.getDepartureAirport().getCode())
                .fromCity(flight.getDepartureAirport().getCity())
                .toCode(flight.getArrivalAirport().getCode())
                .toCity(flight.getArrivalAirport().getCity())
                .departureTime(flight.getDepartureTime().atZone(fromZone).toOffsetDateTime())
                .arrivalTime(flight.getArrivalTime().atZone(toZone).toOffsetDateTime())
                .durationMinutes(duration)
                .aircraftModel(flight.getAircraft().getModel())
                .basePriceEconomy(flight.getBasePriceEconomy())
                .basePriceBusiness(flight.getBasePriceBusiness())
                .status(flight.getStatus())
                .build();
    }
}
