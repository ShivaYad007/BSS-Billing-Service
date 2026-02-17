package com.nwf.billing.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nwf.billing.entity.BillingAdjustment;

@Repository
public interface BillingAdjustmentRepository extends JpaRepository<BillingAdjustment, UUID> {

    List<BillingAdjustment> findByBillingAccountId(UUID billingAccountId);

    List<BillingAdjustment> findByInvoiceId(UUID invoiceId);
}
