package com.nwf.billing.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.nwf.billing.dto.TaxResponse;
import com.nwf.billing.entity.TaxDetail;
import com.nwf.billing.repository.TaxDetailRepository;
import com.nwf.billing.service.TaxDetailsServcie;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class TaxDetailsServcieImpl implements TaxDetailsServcie{
private final TaxDetailRepository taxDetailRepository;

@Override
public TaxResponse getTaxdetailsByInvoiceId(UUID invoiceId) {
	TaxDetail taxDetail = taxDetailRepository.findByInvoiceId(invoiceId);
	return TaxResponse.builder()
	.taxId(taxDetail.getId())
	.invoiceId(invoiceId)
	.taxName(taxDetail.getTaxType())
	.taxRate(taxDetail.getTaxRate())
	.taxAmount(taxDetail.getTaxAmount())
	.build();

}


}
