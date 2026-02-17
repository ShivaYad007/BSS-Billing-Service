package com.nwf.billing.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nwf.billing.entity.PaymentSnapshot;

@Repository
public interface PaymentSnapshotRepository extends JpaRepository<PaymentSnapshot, UUID> {

    Optional<PaymentSnapshot> findByInvoiceId(UUID invoiceId);
}
