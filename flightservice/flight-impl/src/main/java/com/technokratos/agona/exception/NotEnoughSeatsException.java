package com.technokratos.agona.exception;

import com.technokratos.agona.enums.SeatClass;
import com.technokratos.agona.exceptions.BadRequestException;

public class NotEnoughSeatsException extends BadRequestException {
    public NotEnoughSeatsException(SeatClass seatClass, Long requested, Long available) {
        super(String.format("Not enough %s seats: requested %d, available %d",
                seatClass, requested, available));
    }
}
