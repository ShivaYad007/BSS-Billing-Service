package com.nwf.billing.service;

import java.time.LocalDate;

import com.nwf.billing.dto.BillingRunResponse;

public interface BillingRunService {

    /**
     * Executes daily billing run for the given billing date.
     * Generates invoices only for eligible active accounts
     * whose billingCycleDay matches the billing date.
     *
     * @param billingDate date on which billing is executed
     * @return billing run execution summary
     */
    BillingRunResponse startBillingRun(LocalDate billingDate);
}
