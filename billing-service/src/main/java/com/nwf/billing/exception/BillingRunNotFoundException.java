package com.nwf.billing.exception;

public class BillingRunNotFoundException extends RuntimeException {
    public BillingRunNotFoundException(String message) {
        super(message);
    }
}
