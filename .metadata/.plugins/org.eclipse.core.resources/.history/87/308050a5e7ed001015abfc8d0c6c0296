package com.nwf.billing.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.entity.BillingCycle;
import com.nwf.billing.entity.InvoiceLineItem;
import com.nwf.billing.enums.ChargeType;
import com.nwf.billing.service.ChargeCalculationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChargeCalculationServiceImpl implements ChargeCalculationService {

    @Override
    public List<InvoiceLineItem> calculateCharges(
            BillingAccount account,
            BillingCycle billingCycle
    ) {

        List<InvoiceLineItem> items = new ArrayList<>();

        BigDecimal monthlyPrice = getPlanPrice(account.getPlanCode());

        // Check if proration applies
        if (isProrationRequired(account, billingCycle)) {
            items.add(buildProratedCharge(account, billingCycle, monthlyPrice));
        } else {
            items.add(buildBasePlanCharge(billingCycle, monthlyPrice));
        }

        return items;
    }
    
    //Base Plan Charge (Full Month)
    private InvoiceLineItem buildBasePlanCharge(
            BillingCycle billingCycle,
            BigDecimal monthlyPrice
    ) {

        return InvoiceLineItem.builder()
                .description("Monthly Internet Plan")
                .chargeType(ChargeType.BASE_PLAN)
                .startDate(billingCycle.getStartDate())
                .endDate(billingCycle.getEndDate())
                .quantity(1)
                .unitPrice(monthlyPrice)
                .amount(monthlyPrice)
                .build();
    }
    
    //Prorated Charge (Partial Month)
    private InvoiceLineItem buildProratedCharge(
            BillingAccount account,
            BillingCycle billingCycle,
            BigDecimal monthlyPrice
    ) {

        LocalDate serviceStartDate =
                billingCycle.getStartDate().withDayOfMonth(account.getBillingCycleDay());

        long totalDaysInCycle =
                ChronoUnit.DAYS.between(
                        billingCycle.getStartDate(),
                        billingCycle.getEndDate().plusDays(1)
                );

        long activeDays =
                ChronoUnit.DAYS.between(
                        serviceStartDate,
                        billingCycle.getEndDate().plusDays(1)
                );

        BigDecimal proratedAmount = monthlyPrice
                .multiply(BigDecimal.valueOf(activeDays))
                .divide(BigDecimal.valueOf(totalDaysInCycle), 2, RoundingMode.HALF_UP);

        return InvoiceLineItem.builder()
                .description("Prorated Internet Plan")
                .chargeType(ChargeType.PRORATED)
                .startDate(serviceStartDate)
                .endDate(billingCycle.getEndDate())
                .quantity(1)
                .unitPrice(monthlyPrice)
                .amount(proratedAmount)
                .build();
    }
    
    //Proration Check Logic
    private boolean isProrationRequired(
            BillingAccount account,
            BillingCycle billingCycle
    ) {
        return account.getBillingCycleDay() > 1;
    }

    //Plan Price Resolver (Stub for Now)
    private BigDecimal getPlanPrice(String planCode) {

        // Stubbed pricing – replace with Plan Service / Config later
        switch (planCode) {
            case "INTERNET_100":
                return BigDecimal.valueOf(50);
            case "INTERNET_300":
                return BigDecimal.valueOf(70);
            case "INTERNET_500":
                return BigDecimal.valueOf(90);
            default:
                throw new IllegalArgumentException("Unknown plan code: " + planCode);
        }
    }
}


    


