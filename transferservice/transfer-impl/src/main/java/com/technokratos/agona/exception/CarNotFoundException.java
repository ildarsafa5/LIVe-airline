package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

public class CarNotFoundException extends NotFoundException {
    public CarNotFoundException(String message) {
        super(message);
    }
}
