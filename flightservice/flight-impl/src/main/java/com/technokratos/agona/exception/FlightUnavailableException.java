package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.ConflictException;


public class FlightUnavailableException extends ConflictException {
    public FlightUnavailableException(String flight) {
        super(String.format("Flight %s is unavailable", flight));
    }
}
