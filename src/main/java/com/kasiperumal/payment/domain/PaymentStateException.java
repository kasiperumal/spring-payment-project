package com.kasiperumal.payment.domain;

/** The payment's current status does not allow what was asked. */
public class PaymentStateException extends RuntimeException {

    public PaymentStateException(String message) {
        super(message);
    }
}
