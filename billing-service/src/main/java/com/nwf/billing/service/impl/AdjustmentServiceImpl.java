package com.nwf.billing.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.entity.BillingAdjustment;
import com.nwf.billing.entity.BillingCycle;
import com.nwf.billing.repository.BillingAdjustmentRepository;
import com.nwf.billing.service.AdjustmentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdjustmentServiceImpl implements AdjustmentService {

    private final BillingAdjustmentRepository billingAdjustmentRepository;

    @Override
    public BigDecimal calculateAdjustments(
            BillingAccount account,
            BillingCycle billingCycle
    ) {

        List<BillingAdjustment> adjustments =
                billingAdjustmentRepository.findByBillingAccountId(account.getId());

        if (adjustments.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return adjustments.stream()
                .map(this::applyAdjustmentSign)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal applyAdjustmentSign(BillingAdjustment adjustment) {

        switch (adjustment.getAdjustmentType()) {
            case CREDIT:
            case REFUND:
                return adjustment.getAmount().negate();
            case DEBIT:
                return adjustment.getAmount();
            default:
                return BigDecimal.ZERO;
        }
    }
}
