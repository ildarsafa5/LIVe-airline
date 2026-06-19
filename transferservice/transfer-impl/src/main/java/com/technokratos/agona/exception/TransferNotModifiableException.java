package com.technokratos.agona.exception;

import com.technokratos.agona.enums.BookingStatus;
import com.technokratos.agona.enums.TransferStatus;
import com.technokratos.agona.exceptions.ConflictException;

import java.util.UUID;

public class TransferNotModifiableException extends ConflictException {
    public TransferNotModifiableException(UUID transferId, TransferStatus currentStatus) {
        super(String.format("Transfer %s cannot be modified in status %s", transferId, currentStatus));
    }
}
