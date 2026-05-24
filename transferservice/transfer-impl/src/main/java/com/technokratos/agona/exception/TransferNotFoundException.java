package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

import java.util.UUID;

public class TransferNotFoundException extends NotFoundException {
    public TransferNotFoundException(String transferId) {
        super("Transfer %s not found".formatted(transferId));
    }
}
