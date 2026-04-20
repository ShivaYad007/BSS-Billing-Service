package com.nwf.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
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
public class InvoiceResponse {

    private UUID invoiceId;
    private String invoiceNumber;

    // Billing-domain owned identifier
    private UUID billingAccountId;

    private LocalDate invoiceDate;
    private LocalDate dueDate;

    private BigDecimal previousBalance;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BigDecimal amountDue;

    private String status; // GENERATED, PAID, OVERDUE

    private java.util.List<InvoiceLineItemResponse> lineItems;
    private java.util.List<TaxResponse> taxes;
}
