package com.hustle.clinic.modules.accounting.repositories;

import com.hustle.clinic.modules.accounting.entities.LedgerTransaction;
import com.hustle.clinic.modules.accounting.enums.LedgerEntrySourceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Ledger Transaction Repository - Phase 6.1 General Ledger
 * 
 * CRITICAL: UNIQUE constraint on (source_type, source_id)
 * One transaction per business event
 */
@Repository
public interface LedgerTransactionRepository extends JpaRepository<LedgerTransaction, UUID> {
    
    /**
     * Find transaction by source (UNIQUE)
     * 
     * @param sourceType Source type (INVOICE, PAYMENT, INSURANCE_SETTLEMENT)
     * @param sourceId Source entity ID
     * @return Optional transaction
     */
    Optional<LedgerTransaction> findBySourceTypeAndSourceId(
        LedgerEntrySourceType sourceType,
        UUID sourceId
    );
    
    /**
     * Check if transaction exists for source (UNIQUE constraint enforcement)
     * 
     * @param sourceType Source type
     * @param sourceId Source entity ID
     * @return true if exists
     */
    boolean existsBySourceTypeAndSourceId(
        LedgerEntrySourceType sourceType,
        UUID sourceId
    );
    
    /**
     * Find all transactions within date range
     * 
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return List of transactions
     */
    List<LedgerTransaction> findByTransactionDateBetween(
        Instant startDate,
        Instant endDate
    );
    
    /**
     * Find all transactions by source type
     * 
     * @param sourceType Source type
     * @return List of transactions
     */
    List<LedgerTransaction> findBySourceType(LedgerEntrySourceType sourceType);
}
