package com.hustle.clinic.modules.insurance.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hustle.clinic.modules.insurance.entity.InsuranceSettlementTransaction;

/**
 * Repository for Insurance Settlement Transaction - Phase 5.4 Insurance Reconciliation
 */
public interface InsuranceSettlementTransactionRepository extends JpaRepository<InsuranceSettlementTransaction, UUID> {
    
    /**
     * Find all transactions for a settlement
     */
    List<InsuranceSettlementTransaction> findBySettlementIdOrderByReceivedDateAsc(UUID settlementId);
    
    /**
     * Calculate total received amount for a settlement
     */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM InsuranceSettlementTransaction t WHERE t.settlementId = :settlementId AND t.deletedAt IS NULL")
    BigDecimal calculateTotalReceivedAmount(@Param("settlementId") UUID settlementId);
}
