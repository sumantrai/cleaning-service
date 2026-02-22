package com.cleaningservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class NoAvailableCleanersException extends RuntimeException {
    public NoAvailableCleanersException(String message) {
        super(message);
    }
}
