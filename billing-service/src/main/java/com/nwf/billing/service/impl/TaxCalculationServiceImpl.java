package com.nwf.billing.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.nwf.billing.entity.Invoice;
import com.nwf.billing.entity.TaxDetail;
import com.nwf.billing.service.TaxCalculationService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TaxCalculationServiceImpl implements TaxCalculationService {

    @Override
    public BigDecimal calculateTax(BigDecimal amount, String region) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal taxRate = getTaxRate(region);

        return amount
                .multiply(taxRate)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public TaxDetail buildTaxDetail(Invoice invoice, BigDecimal taxAmount) {

        if (taxAmount == null || taxAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        return TaxDetail.builder()
                .id(UUID.randomUUID())
                .invoiceId(invoice.getId())
                .taxType("SALES_TAX")
                .taxRate(getTaxRate(null))
                .taxAmount(taxAmount)
                .build();
    }

    private BigDecimal getTaxRate(String region) {

        // Stubbed logic – replace with Tax Service / Config
        if ("CA".equalsIgnoreCase(region)) {
            return BigDecimal.valueOf(0.0825); // 8.25%
        }
        if ("TX".equalsIgnoreCase(region)) {
            return BigDecimal.valueOf(0.0625); // 6.25%
        }

        return BigDecimal.valueOf(0.05); // Default 5%
    }
}
