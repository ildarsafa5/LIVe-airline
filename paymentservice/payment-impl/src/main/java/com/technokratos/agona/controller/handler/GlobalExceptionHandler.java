package com.technokratos.agona.controller.handler;

import com.technokratos.agona.exceptions.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {


    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<ExceptionResponse> handleServiceException(ServiceException ex) {
        return ResponseEntity
                .status(ex.getStatus())
                .body(ExceptionResponse.builder()
                        .message(ex.getMessage())
                        .exception(ex.getClass().getSimpleName())
                        .build());
    }


    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ExceptionResponse> onAllException(Exception ex) {
        log.error(ex.getMessage());
        return ResponseEntity
                .status(500)
                .body(ExceptionResponse.builder()
                        .message("Internal Server Error")
                        .exception(ex.getClass().getSimpleName())
                        .build());
    }


}
