package com.patika.cohort3.veterinaryapp.exception;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.exc.InvalidFormatException;

import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.WebRequest;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessException(BusinessException ex) {

        return ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "The request conflicts with existing data.");
    }

    @ExceptionHandler(DateTimeParseException.class)
    public ProblemDetail handleDateTimeParseException(DateTimeParseException ex) {
        log.warn("DateTimeParseException: {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Invalid date format. Please use the correct format.");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {
        log.error("Unexpected error", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        Map<String, String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> Objects.requireNonNullElse(fe.getDefaultMessage(), "Invalid value"),
                        (first, second) -> first + "; " + second, LinkedHashMap::new));
        for (ObjectError ge : ex.getBindingResult().getGlobalErrors()) {
            errors.merge(ge.getObjectName(),
                    Objects.requireNonNullElse(ge.getDefaultMessage(), "Invalid value"),
                    (first, second) -> first + "; " + second);
        }

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, "Validation failed");

        problemDetail.setProperty("errors", errors);

        log.debug("Validation failed: {}", errors);

        return ResponseEntity.status(status).body(problemDetail);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ProblemDetail problemDetail;

        if (ex.getCause() instanceof InvalidFormatException ife) {
            // The JSON is well-formed, but one field's value has the wrong type or format.
            String field = ife.getPath().stream()
                    .map(ref -> ref.getPropertyName())
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("."));

            Map<String, String> errors = Map.of(field, invalidValueMessage(ife.getTargetType()));

            problemDetail = ProblemDetail.forStatusAndDetail(status, "Invalid value in request body");
            problemDetail.setProperty("errors", errors);
            log.debug("Invalid value in request body: {}", errors);
        } else {
            // The body is not valid JSON at all: there is no field to point to.
            problemDetail = ProblemDetail.forStatusAndDetail(status, "Malformed JSON request");
            log.debug("Malformed JSON request");
        }

        return ResponseEntity.status(status).body(problemDetail);
    }

    // Tells the client what to send instead, without echoing their value or Java type names.
    private String invalidValueMessage(Class<?> targetType) {
        if (targetType == LocalDateTime.class) {
            return "Invalid value. Expected format: yyyy-MM-dd HH:mm";
        }
        if (targetType == LocalDate.class) {
            return "Invalid value. Expected format: yyyy-MM-dd";
        }
        return "Invalid value";
    }
}
