package com.nwf.billing.service;

import java.util.List;
import java.util.UUID;

import com.nwf.billing.dto.InvoiceLineItemResponse;

public interface InvoiceLineItemService {
    // READ
    List<InvoiceLineItemResponse> getLineItemByInvoiceId(UUID invoiceId);

}
