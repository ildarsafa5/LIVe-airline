package com.technokratos.agona.exception;


import com.technokratos.agona.exceptions.NotFoundException;

public class AirportNotFoundException extends NotFoundException {

    public AirportNotFoundException(String airport) {
        super(String.format("Airport %s not found", airport));
    }
}
