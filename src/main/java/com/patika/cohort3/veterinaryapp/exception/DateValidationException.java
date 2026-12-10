package com.patika.cohort3.veterinaryapp.exception;

import org.springframework.http.HttpStatus;

public class DateValidationException extends BusinessException {
    public DateValidationException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
