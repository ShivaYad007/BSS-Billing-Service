package com.nwf.billing.dto;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceLineItemResponse {

    private UUID lineItemId;
    
    private UUID invoiceId;

    private String description;   // Base Plan / Proration / Add-on

    private BigDecimal amount;

    private String chargeType;     // BASE_PLAN, PRORATION, ADDON
}
