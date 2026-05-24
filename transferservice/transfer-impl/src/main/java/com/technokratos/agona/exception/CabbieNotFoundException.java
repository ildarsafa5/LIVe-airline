package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

public class CabbieNotFoundException extends NotFoundException {
    public CabbieNotFoundException(String message) {
        super(message);
    }
}
