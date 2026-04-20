package com.nwf.billing.service;

import java.util.List;
import java.util.UUID;

import com.nwf.billing.dto.TaxResponse;

public interface TaxDetailsService {
	List<TaxResponse> getTaxdetailsByInvoiceId(UUID invoiceId);
}
