package com.patika.cohort3.veterinaryapp.exception;

import org.springframework.http.HttpStatus;

public class AppointmentExistsException extends BusinessException {
    public AppointmentExistsException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
