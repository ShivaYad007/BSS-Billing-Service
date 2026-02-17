package com.nwf.billing.service;

import java.math.BigDecimal;

import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.entity.BillingCycle;

public interface AdjustmentService {
    BigDecimal calculateAdjustments(
            BillingAccount account,
            BillingCycle billingCycle
    );
}
