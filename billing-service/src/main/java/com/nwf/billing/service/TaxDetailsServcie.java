package com.nwf.billing.service;

import java.util.UUID;

import com.nwf.billing.dto.TaxResponse;

public interface TaxDetailsServcie {
	TaxResponse getTaxdetailsByInvoiceId(UUID invoiceId);
}
