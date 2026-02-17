package com.nwf.billing.exception;

public class BillingCycleClosedException extends RuntimeException {
    public BillingCycleClosedException(String message) {
        super(message);
    }
}
