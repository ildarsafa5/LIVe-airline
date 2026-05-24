package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.ConflictException;

public class NoAvailableCabbieException extends ConflictException {
    public NoAvailableCabbieException(String message) {
        super(message);
    }
}
