package com.technokratos.agona.exception;


import com.technokratos.agona.exceptions.BadRequestException;

import java.util.UUID;

public class TicketNotInBookingException extends BadRequestException {
    public TicketNotInBookingException(UUID ticketId, UUID bookingId) {
        super(String.format("Ticket %s does not belong to booking %s", ticketId, bookingId));
    }
}