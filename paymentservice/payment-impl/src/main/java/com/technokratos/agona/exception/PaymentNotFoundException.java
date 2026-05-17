package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

public class PaymentNotFoundException extends NotFoundException {
    public PaymentNotFoundException(String payment) {
        super(String.format("Payment %s not found", payment));
    }
}
