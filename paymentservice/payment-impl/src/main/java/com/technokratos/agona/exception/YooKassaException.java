package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.ServiceException;
import org.springframework.http.HttpStatus;


public class YooKassaException extends ServiceException {
    public YooKassaException(String message) {
        super(message, HttpStatus.BAD_GATEWAY);
    }
}
