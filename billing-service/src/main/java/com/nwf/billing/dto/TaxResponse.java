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
public class TaxResponse {

    private UUID taxId;
    private UUID invoiceId;

    private String taxName;       // STATE_TAX, FEDERAL_TAX
    private BigDecimal taxRate;   // 0.18
    private BigDecimal taxAmount;
}
