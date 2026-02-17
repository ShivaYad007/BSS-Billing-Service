package com.nwf.billing.service.impl;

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
	public InvoiceLineItemResponse getLineItemByInvoiceId(UUID invoiceId) {
		InvoiceLineItem invoiceLineItem = invoiceLineItemRepository.findByInvoiceId(invoiceId);
		return InvoiceLineItemResponse.builder()
		.lineItemId(invoiceLineItem.getId())
		.invoiceId(invoiceId)
		.description(invoiceLineItem.getDescription())
		.amount(invoiceLineItem.getAmount())
		.chargeType(invoiceLineItem.getChargeType().toString())
		.build();
		
	}



}
