package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.ServiceException;
import org.springframework.http.HttpStatus;

public class PasswordException extends ServiceException {
    public PasswordException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
