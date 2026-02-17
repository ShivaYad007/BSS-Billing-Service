package com.nwf.billing.service;

import java.util.UUID;

import com.nwf.billing.dto.InvoiceLineItemResponse;

public interface InvoiceLineItemService {
    // READ
    InvoiceLineItemResponse getLineItemByInvoiceId(UUID invoiceId);

}
