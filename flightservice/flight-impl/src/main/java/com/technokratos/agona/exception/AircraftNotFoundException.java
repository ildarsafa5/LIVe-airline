package com.technokratos.agona.exception;


import com.technokratos.agona.exceptions.NotFoundException;

public class AircraftNotFoundException extends NotFoundException {

    public AircraftNotFoundException(String aircraft) {
        super(String.format("Aircraft %s not found", aircraft));
    }
}
