package com.nwf.billing.dto;

import java.time.LocalDate;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BillingRunResponse {

    /** Date on which billing was executed (daily run date) */
    private LocalDate billingDate;

    /** Billing cycle month (yyyy-MM) */
    private String cycleMonth;

    /** Total eligible accounts for this billing date */
    private int totalAccounts;

    /** Successfully billed accounts */
    private int successCount;

    /** Failed billing attempts */
    private int failureCount;
    
    /** Skipped billing accounts (existed accounts, other) */
    private int skippedCount;

    /**
     * Billing run status
     * SUCCESS | PARTIAL_SUCCESS | NO_OP
     */
    private String status;
    

    public int getProcessedCount() {
        return successCount + failureCount + skippedCount;
    }
}
