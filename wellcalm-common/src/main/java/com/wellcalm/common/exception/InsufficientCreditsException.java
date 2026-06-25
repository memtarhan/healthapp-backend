package com.wellcalm.common.exception;

import org.springframework.http.HttpStatus;

public class InsufficientCreditsException extends WellCalmException {
    public InsufficientCreditsException(String message) {
        super(message, HttpStatus.PAYMENT_REQUIRED, "INSUFFICIENT_CREDITS");
    }

    public InsufficientCreditsException() {
        super("Insufficient session credits. Please purchase a package.",
                HttpStatus.PAYMENT_REQUIRED, "INSUFFICIENT_CREDITS");
    }
}
