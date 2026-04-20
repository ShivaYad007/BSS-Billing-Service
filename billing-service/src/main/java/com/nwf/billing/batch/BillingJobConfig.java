package com.nwf.billing.batch;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.entity.BillingCycle;
import com.nwf.billing.enums.BillingAccountStatus;
import com.nwf.billing.enums.BillingCycleStatus;
import com.nwf.billing.repository.BillingCycleRepository;
import com.nwf.billing.repository.InvoiceRepository;
import com.nwf.billing.service.InvoiceService;

import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Spring Batch Job configuration for the Billing Run.
 * Implements Chunk-based processing with Paging for high performance.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class BillingJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final EntityManagerFactory entityManagerFactory;
    private final BillingCycleRepository billingCycleRepository;
    private final InvoiceService invoiceService;
    private final InvoiceRepository invoiceRepository;

    private static final int CHUNK_SIZE = 100;

    @Bean
    public Job billingJob(Step billingStep) {
        return new JobBuilder("billingJob", jobRepository)
                .start(billingStep)
                .build();
    }

    @Bean
    public Step billingStep(JpaPagingItemReader<BillingAccount> reader) {
        return new StepBuilder("billingStep", jobRepository)
                .<BillingAccount, BillingAccount>chunk(CHUNK_SIZE, transactionManager)
                .reader(reader)
                .processor(billingProcessor(null, null)) // Scope placeholders
                .writer(billingWriter())
                .listener(new org.springframework.batch.core.ItemReadListener<BillingAccount>() {
                    @Override
                    public void afterRead(BillingAccount item) {
                        log.debug("Read account: {}", item.getAccountId());
                    }
                })
                .build();
    }

    /**
     * Reader: Streams accounts matching the billing date and status.
     * Uses Paging to avoid loading thousands of accounts into memory.
     */
    @Bean
    @StepScope
    public JpaPagingItemReader<BillingAccount> billingReader(
            @Value("#{jobParameters['billingDate']}") String billingDateStr) {
        
        LocalDate billingDate = LocalDate.parse(billingDateStr);
        int billingDay = billingDate.getDayOfMonth();

        log.info("Configuring Batch Reader for Billing Day: {}", billingDay);

        return new JpaPagingItemReaderBuilder<BillingAccount>()
                .name("billingReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString("SELECT ba FROM BillingAccount ba WHERE ba.status = :status AND ba.billingCycleDay = :day")
                .parameterValues(Map.of(
                        "status", BillingAccountStatus.ACTIVE,
                        "day", billingDay
                ))
                .pageSize(CHUNK_SIZE)
                .build();
    }

    /**
     * Processor: Executes the complex invoice generation logic for each account.
     */
    @Bean
    @StepScope
    public ItemProcessor<BillingAccount, BillingAccount> billingProcessor(
            @Value("#{jobParameters['billingDate']}") String billingDateStr,
            @Value("#{jobParameters['cycleMonth']}") String cycleMonth) {

        return account -> {
            LocalDate billingDate = LocalDate.parse(billingDateStr);
            log.info("Processing account: {} for billing date: {}", account.getAccountId(), billingDate);
            
            // Resolve or Create Billing Cycle
            BillingCycle cycle = billingCycleRepository.findByCycleMonth(cycleMonth)
                    .orElseGet(() -> {
                        log.info("Creating new billing cycle for: {}", cycleMonth);
                        return createBillingCycle(cycleMonth, billingDate);
                    });

            // Check if invoice already exists to ensure idempotency
            boolean exists = invoiceRepository.existsByBillingAccountIdAndBillingCycleId(account.getId(), cycle.getId());
            
            if (exists) {
                log.warn("Invoice already exists for account {} in cycle {}. Skipping.", account.getAccountId(), cycleMonth);
                return null; // Skipping this item
            }

            log.info("Generating invoice for account: {}", account.getAccountId());
            invoiceService.generateInvoice(account, cycle, billingDate);
            return account;
        };
    }

    /**
     * Writer: Simple completion logger (The actual persistence happens inside InvoiceService).
     * In a strict Batch pattern, the writer would handle the save, but here we reuse 
     * the existing Service logic for consistency.
     */
    @Bean
    public ItemWriter<BillingAccount> billingWriter() {
        return chunk -> log.debug("Committed batch of {} invoices", chunk.size());
    }

    private BillingCycle createBillingCycle(String cycleMonth, LocalDate billingDate) {
        BillingCycle cycle = BillingCycle.builder()
                .id(UUID.randomUUID())
                .cycleMonth(cycleMonth)
                .startDate(billingDate.withDayOfMonth(1))
                .endDate(billingDate.withDayOfMonth(billingDate.lengthOfMonth()))
                .status(BillingCycleStatus.OPEN)
                .build();
        return billingCycleRepository.save(cycle);
    }
}
