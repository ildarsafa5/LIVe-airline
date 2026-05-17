package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

import java.util.UUID;

public class TicketNotFoundException extends NotFoundException {
    public TicketNotFoundException(UUID ticketId) {
        super(String.format("Ticket not found: %s", ticketId));
    }
}