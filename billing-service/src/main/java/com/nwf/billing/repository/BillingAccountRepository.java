package com.nwf.billing.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.enums.BillingAccountStatus;

@Repository
public interface BillingAccountRepository extends JpaRepository<BillingAccount, UUID> {

    Optional<BillingAccount> findByAccountId(String accountId);

    List<BillingAccount> findByStatus(BillingAccountStatus status);
    
    List<BillingAccount> findByStatusAndBillingCycleDay(BillingAccountStatus status, int billingCycleDay);
    
}
