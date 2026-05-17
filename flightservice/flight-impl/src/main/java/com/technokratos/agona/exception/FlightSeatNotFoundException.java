package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

public class FlightSeatNotFoundException extends NotFoundException {
    public FlightSeatNotFoundException(String flightSeat) {
        super(String.format("flight seat %s not found", flightSeat));
    }
}
