package com.nwf.billing.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nwf.billing.entity.TaxDetail;

@Repository
public interface TaxDetailRepository extends JpaRepository<TaxDetail, UUID> {

    TaxDetail findByInvoiceId(UUID invoiceId);
}
