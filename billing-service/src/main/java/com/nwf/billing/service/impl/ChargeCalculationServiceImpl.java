package com.nwf.billing.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.nwf.billing.common.constants.BillingConstants.PlanPrices;
import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.entity.BillingCycle;
import com.nwf.billing.entity.InvoiceLineItem;
import com.nwf.billing.enums.ChargeType;
import com.nwf.billing.service.ChargeCalculationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation for calculating billing charges, including base plan
 * fees and proration logic for partial billing cycles.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChargeCalculationServiceImpl implements ChargeCalculationService {

    /**
     * Orchestrates the calculation of all line items for an account within a specific cycle.
     *
     * @param account      The billing account to process.
     * @param billingCycle The current billing cycle context.
     * @return A list of {@link InvoiceLineItem} representing the calculated charges.
     */
    @Override
    public List<InvoiceLineItem> calculateCharges(BillingAccount account, BillingCycle billingCycle) {
        log.debug("Calculating charges for account: {} in cycle: {}", account.getAccountId(), billingCycle.getCycleMonth());
        
        List<InvoiceLineItem> items = new ArrayList<>();
        BigDecimal monthlyPrice = resolvePlanPrice(account.getPlanCode());

        if (isProrationRequired(account, billingCycle)) {
            items.add(buildProratedCharge(account, billingCycle, monthlyPrice));
        } else {
            items.add(buildBasePlanCharge(billingCycle, monthlyPrice));
        }

        return items;
    }

    /**
     * Builds a standard full-month charge for the base plan.
     */
    private InvoiceLineItem buildBasePlanCharge(BillingCycle billingCycle, BigDecimal monthlyPrice) {
        return InvoiceLineItem.builder()
                .description("Monthly Internet Plan - Full Cycle")
                .chargeType(ChargeType.BASE_PLAN)
                .startDate(billingCycle.getStartDate())
                .endDate(billingCycle.getEndDate())
                .quantity(1)
                .unitPrice(monthlyPrice)
                .amount(monthlyPrice)
                .build();
    }

    /**
     * Calculates and builds a prorated charge for accounts that started mid-cycle.
     */
    private InvoiceLineItem buildProratedCharge(BillingAccount account, BillingCycle billingCycle, BigDecimal monthlyPrice) {
        LocalDate serviceStartDate = billingCycle.getStartDate().withDayOfMonth(account.getBillingCycleDay());

        long totalDaysInCycle = ChronoUnit.DAYS.between(billingCycle.getStartDate(), billingCycle.getEndDate().plusDays(1));
        long activeDays = ChronoUnit.DAYS.between(serviceStartDate, billingCycle.getEndDate().plusDays(1));

        BigDecimal proratedAmount = monthlyPrice
                .multiply(BigDecimal.valueOf(activeDays))
                .divide(BigDecimal.valueOf(totalDaysInCycle), 2, RoundingMode.HALF_UP);

        log.info("Applying proration: {}/{} days for account starting on day {}", activeDays, totalDaysInCycle, account.getBillingCycleDay());

        return InvoiceLineItem.builder()
                .description("Prorated Internet Plan - Partial Cycle")
                .chargeType(ChargeType.PRORATED)
                .startDate(serviceStartDate)
                .endDate(billingCycle.getEndDate())
                .quantity(1)
                .unitPrice(monthlyPrice)
                .amount(proratedAmount)
                .build();
    }

    /**
     * Logic to determine if a customer should be billed for a partial month.
     */
    private boolean isProrationRequired(BillingAccount account, BillingCycle billingCycle) {
        // Industry standard: If billing day is not the 1st, the first month is usually prorated.
        return account.getBillingCycleDay() > 1;
    }

    /**
     * Resolves the price for a plan code. In a mature system, this would call an external Product/Catalog Service.
     */
    private BigDecimal resolvePlanPrice(String planCode) {
        return switch (planCode) {
            case "INTERNET_100" -> PlanPrices.INTERNET_100;
            case "INTERNET_300" -> PlanPrices.INTERNET_300;
            case "INTERNET_500" -> PlanPrices.INTERNET_500;
            default -> {
                log.error("Invalid plan code detected: {}", planCode);
                throw new IllegalArgumentException("Unknown plan code: " + planCode);
            }
        };
    }
}
