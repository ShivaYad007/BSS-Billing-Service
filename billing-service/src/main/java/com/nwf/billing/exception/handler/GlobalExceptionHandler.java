package com.nwf.billing.exception.handler;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.nwf.billing.common.error.ErrorCodes;
import com.nwf.billing.dto.CustomApiResponse;
import com.nwf.billing.exception.BillingCycleClosedException;
import com.nwf.billing.exception.BillingRunNotFoundException;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BillingCycleClosedException.class)
    public ResponseEntity<CustomApiResponse<Void>> handleCycleClosed(
            BillingCycleClosedException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(CustomApiResponse.failure(
                        ex.getMessage(),
                        ErrorCodes.BILLING_CYCLE_CLOSED
                ));
    }

    @ExceptionHandler(BillingRunNotFoundException.class)
    public ResponseEntity<CustomApiResponse<Void>> handleNotFound(
            BillingRunNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(CustomApiResponse.failure(
                        ex.getMessage(),
                        ErrorCodes.BILLING_RUN_NOT_FOUND
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CustomApiResponse<Void>> handleValidation(
            MethodArgumentNotValidException ex) {

        return ResponseEntity.badRequest()
                .body(CustomApiResponse.failure(
                        "Validation failed",
                        ErrorCodes.VALIDATION_ERROR
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CustomApiResponse<Void>> handleGeneric(Exception ex) {

        log.error("Unhandled exception", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomApiResponse.failure(
                        "Unexpected error occurred",
                        ErrorCodes.INTERNAL_SERVER_ERROR
                ));
    }
}
