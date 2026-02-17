package com.nwf.billing.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nwf.billing.entity.BillingCycle;

@Repository
public interface BillingCycleRepository extends JpaRepository<BillingCycle, UUID> {

    Optional<BillingCycle> findByCycleMonth(String cycleMonth);

    boolean existsByCycleMonth(String cycleMonth);
}
