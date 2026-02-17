package com.nwf.billing.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.nwf.billing.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "payment_snapshot",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_invoice_payment",
        columnNames = "invoice_id"
    )
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentSnapshot {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 36, nullable = false)
    private UUID id;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "invoice_id", nullable = false, length = 36)
    private UUID invoiceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;

    @Column(name = "paid_amount")
    private BigDecimal paidAmount;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
}
