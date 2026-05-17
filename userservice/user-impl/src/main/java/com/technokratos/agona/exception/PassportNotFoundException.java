package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

public class PassportNotFoundException extends NotFoundException {
    public PassportNotFoundException(String message) {
        super(message);
    }
}
