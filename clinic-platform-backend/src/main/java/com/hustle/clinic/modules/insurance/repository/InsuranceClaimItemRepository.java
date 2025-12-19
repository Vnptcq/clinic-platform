package com.hustle.clinic.modules.insurance.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hustle.clinic.modules.insurance.entity.InsuranceClaimItem;

public interface InsuranceClaimItemRepository extends JpaRepository<InsuranceClaimItem, UUID> {
    
    List<InsuranceClaimItem> findByClaimId(UUID claimId);
    
    /**
     * Calculate total insurance amount for a claim
     */
    @Query("SELECT COALESCE(SUM(ici.coveredAmount), 0) FROM InsuranceClaimItem ici " +
           "WHERE ici.claimId = :claimId")
    BigDecimal sumCoveredAmountByClaimId(@Param("claimId") Long claimId);
}
