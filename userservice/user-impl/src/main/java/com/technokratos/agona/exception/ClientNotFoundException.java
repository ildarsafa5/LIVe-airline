package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

public class ClientNotFoundException extends NotFoundException {
    public ClientNotFoundException(String message) {
        super(message);
    }
}
