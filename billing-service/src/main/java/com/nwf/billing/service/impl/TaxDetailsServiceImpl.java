package com.nwf.billing.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.nwf.billing.dto.TaxResponse;
import com.nwf.billing.entity.TaxDetail;
import com.nwf.billing.repository.TaxDetailRepository;
import com.nwf.billing.service.TaxDetailsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of {@link TaxDetailsService} providing operations to retrieve tax details
 * associated with billing invoices.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TaxDetailsServiceImpl implements TaxDetailsService {

    private final TaxDetailRepository taxDetailRepository;

    /**
     * Retrieves the tax details for a specific invoice.
     *
     * @param invoiceId The unique identifier of the invoice.
     * @return A {@link TaxResponse} containing the tax breakdown.
     */
    @Override
    public List<TaxResponse> getTaxdetailsByInvoiceId(UUID invoiceId) {
        log.debug("Fetching tax details for invoice ID: {}", invoiceId);
        
        return taxDetailRepository.findByInvoiceId(invoiceId).stream()
                .map(taxDetail -> TaxResponse.builder()
                        .taxId(taxDetail.getId())
                        .invoiceId(invoiceId)
                        .taxName(taxDetail.getTaxType())
                        .taxRate(taxDetail.getTaxRate())
                        .taxAmount(taxDetail.getTaxAmount())
                        .build())
                .toList();
    }
}
