package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

public class FlightNotFoundException extends NotFoundException {
    public FlightNotFoundException(String flight) {
        super(String.format("Flight %s not found", flight));
    }
}
