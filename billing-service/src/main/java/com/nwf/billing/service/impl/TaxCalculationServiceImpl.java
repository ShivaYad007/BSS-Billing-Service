package com.nwf.billing.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.nwf.billing.common.constants.BillingConstants;
import com.nwf.billing.entity.Invoice;
import com.nwf.billing.entity.TaxDetail;
import com.nwf.billing.service.TaxCalculationService;

import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation for calculating regional taxes and generating tax-related line items.
 */
@Service
@Slf4j
public class TaxCalculationServiceImpl implements TaxCalculationService {

    /**
     * Calculates tax amount for a given subtotal based on regional rules.
     *
     * @param amount The taxable subtotal.
     * @param region The tax jurisdiction (e.g., CA, TX).
     * @return The calculated tax amount.
     */
    @Override
    public BigDecimal calculateTax(BigDecimal amount, String region) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.debug("Zero or null amount provided; skipping tax calculation.");
            return BigDecimal.ZERO;
        }

        BigDecimal taxRate = resolveTaxRate(region);
        BigDecimal taxAmount = amount.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

        log.debug("Calculated {} tax for region {} on amount {}", taxAmount, region, amount);
        return taxAmount;
    }

    /**
     * Constructs a {@link TaxDetail} entity for persistence.
     *
     * @param invoice   The invoice to which this tax belongs.
     * @param taxAmount The total tax calculated.
     * @return A populated {@link TaxDetail} object.
     */
    @Override
    public TaxDetail buildTaxDetail(Invoice invoice, BigDecimal taxAmount) {
        if (taxAmount == null || taxAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        return TaxDetail.builder()
                .id(UUID.randomUUID())
                .invoiceId(invoice.getId())
                .taxType(BillingConstants.DEFAULT_TAX_TYPE)
                .taxRate(resolveTaxRate(null)) // Generic rate for detail if region is ambiguous here
                .taxAmount(taxAmount)
                .build();
    }

    /**
     * Resolves tax rate based on jurisdiction. In a live environment, this would integrate 
     * with a tax engine like Avalara or a dedicated Tax Service.
     */
    private BigDecimal resolveTaxRate(String region) {
        if (region == null) return BillingConstants.DEFAULT_TAX_RATE;

        return switch (region.toUpperCase()) {
            case "CA" -> BigDecimal.valueOf(0.0825); // California 8.25%
            case "TX" -> BigDecimal.valueOf(0.0625); // Texas 6.25%
            default -> BillingConstants.DEFAULT_TAX_RATE;
        };
    }
}
