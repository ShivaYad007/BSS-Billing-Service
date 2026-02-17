package com.nwf.billing.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.nwf.billing.dto.InvoiceResponse;
import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.entity.BillingCycle;

public interface InvoiceService {

    // WRITE (used by Billing Run)
    void generateInvoice(BillingAccount account, BillingCycle billingCycle, LocalDate billingDate);

    // READ (used by Controller)
    InvoiceResponse getInvoiceById(UUID invoiceId);

    List<InvoiceResponse> getInvoiceByBillingAccountId(UUID billingAccountId);

    List<InvoiceResponse> getInvoicesByBillingCycleId(UUID billingCycleId);
    
    List<InvoiceResponse> getAllInvoices();
}
