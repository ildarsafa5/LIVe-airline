package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.TicketResponse;
import com.technokratos.agona.model.Ticket;
import com.technokratos.agona.model.FlightSeat;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    public TicketResponse toResponse(Ticket ticket) {
        FlightSeat seat = ticket.getFlightSeat();
        String seatNumber = seat != null ? seat.getAircraftSeat().getSeatNumber() : null;

        return TicketResponse.builder()
                .id(ticket.getId())
                .flightId(ticket.getFlight().getId())
                .flightNumber(ticket.getFlight().getFlightNumber())
                .firstName(ticket.getFirstName())
                .lastName(ticket.getLastName())
                .middleName(ticket.getMiddleName())
                .passport(ticket.getPassport())
                .passengerCategory(ticket.getPassengerCategory())
                .seatClass(ticket.getSeatClass())
                .price(ticket.getPrice())
                .seatNumber(seatNumber)
                .build();
    }
}