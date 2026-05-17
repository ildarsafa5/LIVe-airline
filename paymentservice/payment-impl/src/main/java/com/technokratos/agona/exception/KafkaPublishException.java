package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.ServiceException;
import org.springframework.http.HttpStatus;

public class KafkaPublishException extends ServiceException {
    public KafkaPublishException(String message) {
        super(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}