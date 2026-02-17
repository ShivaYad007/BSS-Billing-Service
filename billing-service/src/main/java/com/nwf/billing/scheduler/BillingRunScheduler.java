package com.nwf.billing.scheduler;

import java.time.LocalDate;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.nwf.billing.dto.BillingRunResponse;
import com.nwf.billing.service.BillingRunService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class BillingRunScheduler {

    private final BillingRunService billingRunService;

    public BillingRunScheduler(BillingRunService billingRunService) {
        this.billingRunService = billingRunService;
    }

    /**
     * Runs every day at 2 AM
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void runDailyBilling() {

    	LocalDate billingDate = LocalDate.now(); // 🔑 THIS IS THE KEY
        log.info("Billing Scheduler started");

        try {
            BillingRunResponse response = billingRunService.startBillingRun(billingDate);

            log.info("Billing Scheduler completed | Total={} Success={} Failed={} Skipped={}",
                    response.getTotalAccounts(),
                    response.getSuccessCount(),
                    response.getFailureCount(),
                    response.getSkippedCount());

        } catch (Exception ex) {
            log.error("Billing Scheduler failed", ex);
        }
    }
}
