package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.ConflictException;

public class AirportAlreadyExistsException extends ConflictException {
    public AirportAlreadyExistsException(String airport) {
        super(String.format("Airport %s already exists", airport));
    }
}
