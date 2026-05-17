package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.ServiceException;
import org.springframework.http.HttpStatus;

public class MinioUploadException extends ServiceException {

    public MinioUploadException(String message) {
        super(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
