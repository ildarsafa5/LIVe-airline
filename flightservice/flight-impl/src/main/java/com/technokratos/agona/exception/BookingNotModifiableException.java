package com.technokratos.agona.exception;

import com.technokratos.agona.enums.BookingStatus;
import com.technokratos.agona.exceptions.ConflictException;

import java.util.UUID;

public class BookingNotModifiableException extends ConflictException {
    public BookingNotModifiableException(UUID bookingId, BookingStatus currentStatus) {
        super(String.format("Booking %s cannot be modified in status %s", bookingId, currentStatus));
    }
}
