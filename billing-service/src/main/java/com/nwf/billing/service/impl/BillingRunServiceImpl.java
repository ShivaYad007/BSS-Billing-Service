package com.nwf.billing.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.nwf.billing.dto.BillingRunResponse;
import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.entity.BillingCycle;
import com.nwf.billing.enums.BillingAccountStatus;
import com.nwf.billing.enums.BillingCycleStatus;
import com.nwf.billing.repository.BillingAccountRepository;
import com.nwf.billing.repository.BillingCycleRepository;
import com.nwf.billing.repository.InvoiceRepository;
import com.nwf.billing.service.BillingRunService;
import com.nwf.billing.service.InvoiceService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BillingRunServiceImpl implements BillingRunService {

    private final BillingAccountRepository billingAccountRepository;
    private final BillingCycleRepository billingCycleRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;

    @Override
    public BillingRunResponse startBillingRun(LocalDate billingDate) {

        log.info("Starting billing run for date: {}", billingDate);

        // 1️⃣ Resolve billing cycle (MONTH based)
        String cycleMonth = billingDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));

        BillingCycle billingCycle = billingCycleRepository
                .findByCycleMonth(cycleMonth)
                .orElseGet(() -> createBillingCycle(cycleMonth, billingDate));

        // 2️⃣ Fetch eligible accounts for today
        int billingDay = billingDate.getDayOfMonth();

        List<BillingAccount> eligibleAccounts =
                billingAccountRepository.findByStatusAndBillingCycleDay(
                        BillingAccountStatus.ACTIVE,
                        billingDay
                );

        log.info("Found {} eligible accounts for billing date {}",
                eligibleAccounts.size(), billingDate);

        int successCount = 0;
        int failureCount = 0;
        int skippedCount = 0;

        // 3️⃣ Generate invoices
        for (BillingAccount account : eligibleAccounts) {
            try {

                boolean invoiceExists =
                        invoiceRepository.existsByBillingAccountIdAndBillingCycleId(
                                account.getId(),
                                billingCycle.getId()
                        );

                if (invoiceExists) {
                    skippedCount++;
                    log.warn("Invoice already exists for account {} and cycle {}",
                            account.getAccountId(), cycleMonth);
                    continue;
                }

                invoiceService.generateInvoice(account, billingCycle, billingDate);
                successCount++;

            } catch (Exception ex) {
                failureCount++;
                log.error("Failed billing for account {}",
                        account.getAccountId(), ex);
            }
        }

        // 4️⃣ Determine final status (industry standard)
        String status;
        if (eligibleAccounts.isEmpty() || successCount == 0 && skippedCount > 0) {
            status = "NO_OP";
        } else if (failureCount > 0) {
            status = "PARTIAL_SUCCESS";
        } else {
            status = "SUCCESS";
        }

        return BillingRunResponse.builder()
                .billingDate(billingDate)
                .cycleMonth(cycleMonth)
                .totalAccounts(eligibleAccounts.size())
                .successCount(successCount)
                .failureCount(failureCount)
                .skippedCount(skippedCount)
                .status(status)
                .build();
    }

    private BillingCycle createBillingCycle(String cycleMonth, LocalDate billingDate) {

        BillingCycle cycle = BillingCycle.builder()
                .id(UUID.randomUUID())
                .cycleMonth(cycleMonth)
                .startDate(billingDate.withDayOfMonth(1))
                .endDate(billingDate.withDayOfMonth(billingDate.lengthOfMonth()))
                .status(BillingCycleStatus.OPEN)
                .build();

        billingCycleRepository.save(cycle);

        log.info("Created new billing cycle {}", cycleMonth);
        return cycle;
    }
}

