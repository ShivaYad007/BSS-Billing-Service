package com.nwf.billing.dto.kafka;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.nwf.billing.enums.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentEvent {
    private UUID invoiceId;
    private PaymentStatus paymentStatus;
    private BigDecimal paidAmount;
    private LocalDateTime paymentTimestamp;
}
