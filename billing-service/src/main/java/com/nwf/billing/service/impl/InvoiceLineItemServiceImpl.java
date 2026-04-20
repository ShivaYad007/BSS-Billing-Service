package com.nwf.billing.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.nwf.billing.dto.InvoiceLineItemResponse;
import com.nwf.billing.entity.InvoiceLineItem;
import com.nwf.billing.repository.InvoiceLineItemRepository;
import com.nwf.billing.service.InvoiceLineItemService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceLineItemServiceImpl implements InvoiceLineItemService{
		
	private final InvoiceLineItemRepository invoiceLineItemRepository;
	  
	@Override
	public List<InvoiceLineItemResponse> getLineItemByInvoiceId(UUID invoiceId) {
		return invoiceLineItemRepository.findByInvoiceId(invoiceId).stream()
				.map(invoiceLineItem -> InvoiceLineItemResponse.builder()
						.lineItemId(invoiceLineItem.getId())
						.invoiceId(invoiceId)
						.description(invoiceLineItem.getDescription())
						.amount(invoiceLineItem.getAmount())
						.chargeType(invoiceLineItem.getChargeType().toString())
						.build())
				.toList();
	}



}
