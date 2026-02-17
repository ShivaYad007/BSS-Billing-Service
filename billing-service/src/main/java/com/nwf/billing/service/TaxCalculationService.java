package com.nwf.billing.service;

import java.math.BigDecimal;

import com.nwf.billing.entity.Invoice;
import com.nwf.billing.entity.TaxDetail;

public interface TaxCalculationService {
    BigDecimal calculateTax(BigDecimal amount, String region);
    TaxDetail buildTaxDetail(Invoice invoice, BigDecimal taxAmount);
}
