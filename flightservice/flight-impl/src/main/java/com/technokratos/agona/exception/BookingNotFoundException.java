package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

public class BookingNotFoundException extends NotFoundException {
    public BookingNotFoundException(String booking) {
        super(String.format("Booking %s not found", booking));
    }
}
