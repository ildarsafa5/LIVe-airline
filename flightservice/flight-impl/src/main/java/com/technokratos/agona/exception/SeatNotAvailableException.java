package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.ConflictException;

import java.util.UUID;

public class SeatNotAvailableException extends ConflictException {
    public SeatNotAvailableException(UUID flightSeatId) {
        super(String.format("Seat %s is not available", flightSeatId));
    }
}
