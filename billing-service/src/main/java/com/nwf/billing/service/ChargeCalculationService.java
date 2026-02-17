package com.nwf.billing.service;

import java.util.List;

import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.entity.BillingCycle;
import com.nwf.billing.entity.InvoiceLineItem;

public interface ChargeCalculationService {
    List<InvoiceLineItem> calculateCharges(
            BillingAccount account,
            BillingCycle billingCycle
    );
}
