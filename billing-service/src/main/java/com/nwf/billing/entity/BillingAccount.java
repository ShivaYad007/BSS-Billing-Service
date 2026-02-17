package com.nwf.billing.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.nwf.billing.enums.BillingAccountStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "billing_account")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillingAccount {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR) // Forces Java UUID -> MySQL CHAR(36)
    @Column(length = 36, nullable = false)
    private UUID id;

    @Column(name = "account_id", nullable = false, unique = true)
    private String accountId;

    @Column(name = "billing_cycle_day", nullable = false)
    private Integer billingCycleDay;

    @Column(name = "plan_code", nullable = false)
    private String planCode;

    @Column(name = "tax_region")
    private String taxRegion;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BillingAccountStatus status;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
