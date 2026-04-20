package com.nwf.billing.dto.kafka;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceGeneratedEvent {
    private UUID invoiceId;
    private String invoiceNumber;
    private UUID billingAccountId;
    private BigDecimal totalAmount;
    private LocalDate dueDate;
    private LocalDate invoiceDate;
}
