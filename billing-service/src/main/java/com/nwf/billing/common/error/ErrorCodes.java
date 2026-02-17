package com.nwf.billing.common.error;

public final class ErrorCodes {

    private ErrorCodes() {}

    public static final String BILLING_CYCLE_CLOSED = "BILLING_409_CYCLE_CLOSED";
    public static final String BILLING_RUN_NOT_FOUND = "BILLING_404_NOT_FOUND";
    public static final String VALIDATION_ERROR = "COMMON_400_VALIDATION_ERROR";
    public static final String INTERNAL_SERVER_ERROR = "COMMON_500_INTERNAL_ERROR";
}

