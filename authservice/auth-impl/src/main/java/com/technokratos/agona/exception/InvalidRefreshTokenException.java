package com.technokratos.agona.exception;


import com.technokratos.agona.exceptions.AuthenticationException;


public class InvalidRefreshTokenException extends AuthenticationException {
    public InvalidRefreshTokenException(String message) {
        super(message);
    }
}
