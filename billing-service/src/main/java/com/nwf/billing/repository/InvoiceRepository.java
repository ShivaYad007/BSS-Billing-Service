package com.nwf.billing.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nwf.billing.entity.Invoice;
import com.nwf.billing.enums.InvoiceStatus;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    boolean existsByBillingAccountIdAndBillingCycleId(
            UUID billingAccountId,
            UUID billingCycleId
    );

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    List<Invoice> findByStatus(InvoiceStatus status);

    List<Invoice> findByBillingAccountId(UUID billingAccountId);
    
    List<Invoice> findByBillingCycleId(UUID billingCycleId);

    Optional<Invoice> findFirstByBillingAccountIdOrderByInvoiceDateDesc(UUID billingAccountId);
}
