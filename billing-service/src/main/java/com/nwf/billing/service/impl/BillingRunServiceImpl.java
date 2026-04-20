package com.nwf.billing.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.nwf.billing.dto.BillingRunResponse;
import com.nwf.billing.service.BillingRunService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation that triggers the billing run as an asynchronous Spring Batch Job.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BillingRunServiceImpl implements BillingRunService {

    private final JobLauncher jobLauncher; // Uses the default synchronous launcher
    
    private final Job billingJob;

    @Override
    public BillingRunResponse startBillingRun(LocalDate billingDate) {
        log.info("Request received to start billing run for date: {}", billingDate);

        String cycleMonth = billingDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));

        try {
            // Prepare Job Parameters (Industry standard: add timestamp to allow multiple runs)
            JobParameters params = new JobParametersBuilder()
                    .addString("billingDate", billingDate.toString())
                    .addString("cycleMonth", cycleMonth)
                    .addLong("timestamp", System.currentTimeMillis())
                    .toJobParameters();

            log.info("Launching Spring Batch Job: billingJob for cycle: {}", cycleMonth);
            
            // Launch Job Synchronously to get results for the response
            var execution = jobLauncher.run(billingJob, params);
            
            // Extract counts from the StepExecutions
            int successCount = 0;
            int failureCount = 0;
            int skippedCount = 0;
            int totalAccounts = 0;

            var stepExecutions = execution.getStepExecutions();
            for (var stepExecution : stepExecutions) {
                successCount += (int) stepExecution.getWriteCount();
                failureCount += (int) stepExecution.getProcessSkipCount(); // Assuming skips are failures in some contexts
                skippedCount += (int) stepExecution.getFilterCount(); // Processor returning null counts as filter
                totalAccounts += (int) stepExecution.getReadCount();
            }

            log.info("Billing job completed with status: {}. Processed {} accounts.", 
                    execution.getStatus(), totalAccounts);

            return BillingRunResponse.builder()
                    .billingDate(billingDate)
                    .cycleMonth(cycleMonth)
                    .totalAccounts(totalAccounts)
                    .successCount(successCount)
                    .failureCount(failureCount)
                    .skippedCount(skippedCount)
                    .status(execution.getStatus().toString())
                    .build();

        } catch (Exception e) {
            log.error("Failed to launch billing job for date {}", billingDate, e);
            throw new RuntimeException("Billing Job Launch Failed", e);
        }
    }
}
