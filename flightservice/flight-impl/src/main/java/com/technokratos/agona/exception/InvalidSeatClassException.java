package com.technokratos.agona.exception;

import com.technokratos.agona.enums.SeatClass;
import com.technokratos.agona.exceptions.BadRequestException;

public class InvalidSeatClassException extends BadRequestException {
    public InvalidSeatClassException(SeatClass seatClass, SeatClass ticketClass) {
        super(String.format("Cannot select %s seat for %s class ticket", seatClass, ticketClass));
    }
}