package com.nwf.billing.common.constants;

import java.math.BigDecimal;

/**
 * Centralized business constants for the Billing Service.
 * Follows industry standards by moving hardcoded values out of service logic.
 */
public final class BillingConstants {

    private BillingConstants() {
        // Private constructor to prevent instantiation
    }

    // --- Late Fee Configuration ---
    public static final BigDecimal LATE_FEE_AMOUNT = BigDecimal.valueOf(10.00);
    public static final int LATE_FEE_GRACE_PERIOD_DAYS = 5;

    // --- Invoice Configuration ---
    public static final int INVOICE_DUE_DAYS = 15;
    public static final String INVOICE_PREFIX = "INV-";

    // --- Tax Configuration (Default) ---
    public static final BigDecimal DEFAULT_TAX_RATE = BigDecimal.valueOf(0.05);
    public static final String DEFAULT_TAX_TYPE = "SALES_TAX";

    // --- Plan Pricing (Internal Stubs - typically externalized to a Product Service) ---
    public static final class PlanPrices {
        public static final BigDecimal INTERNET_100 = BigDecimal.valueOf(50.00);
        public static final BigDecimal INTERNET_300 = BigDecimal.valueOf(70.00);
        public static final BigDecimal INTERNET_500 = BigDecimal.valueOf(90.00);
    }
}
