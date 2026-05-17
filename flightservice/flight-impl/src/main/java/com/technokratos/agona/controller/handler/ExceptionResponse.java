package com.technokratos.agona.controller.handler;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExceptionResponse {

    private final String message;
    private final String exception;

}
