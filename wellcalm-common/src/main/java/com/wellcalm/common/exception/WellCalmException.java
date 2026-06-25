package com.wellcalm.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base exception for all WellCalm services
 */
@Getter
public class WellCalmException extends RuntimeException {
    private final HttpStatus status;
    private final String errorCode;

    public WellCalmException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public WellCalmException(String message, HttpStatus status) {
        this(message, status, status.name());
    }
}
