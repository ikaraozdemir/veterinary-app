package com.patika.cohort3.veterinaryapp.exception;

import org.springframework.http.HttpStatus;

public class DoctorNotAvailableException extends BusinessException {
    public DoctorNotAvailableException(String message) {
        super(message, HttpStatus.UNPROCESSABLE_CONTENT);
    }
}
