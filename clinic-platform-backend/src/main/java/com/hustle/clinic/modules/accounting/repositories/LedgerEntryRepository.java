package com.hustle.clinic.modules.accounting.repositories;

import com.hustle.clinic.modules.accounting.entities.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Ledger Entry Repository - Phase 6.1 General Ledger
 * 
 * Query individual debit/credit entries
 */
@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {
    
    /**
     * Find all entries for a transaction
     * 
     * @param transactionId Transaction ID
     * @return List of entries (debits and credits)
     */
    List<LedgerEntry> findByTransactionId(UUID transactionId);
    
    /**
     * Find all entries for an account
     * 
     * @param accountId Account ID
     * @return List of entries
     */
    List<LedgerEntry> findByAccountId(UUID accountId);
    
    /**
     * Calculate total debits for account within date range
     * 
     * @param accountId Account ID
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return Sum of debit amounts (NULL-safe)
     */
    @Query("""
        SELECT COALESCE(SUM(le.debitAmount), 0)
        FROM LedgerEntry le
        JOIN le.transaction lt
        WHERE le.account.id = :accountId
        AND lt.transactionDate BETWEEN :startDate AND :endDate
        AND le.debitAmount IS NOT NULL
    """)
    BigDecimal sumDebitByAccountIdAndDateRange(
        @Param("accountId") UUID accountId,
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate
    );
    
    /**
     * Calculate total credits for account within date range
     * 
     * @param accountId Account ID
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return Sum of credit amounts (NULL-safe)
     */
    @Query("""
        SELECT COALESCE(SUM(le.creditAmount), 0)
        FROM LedgerEntry le
        JOIN le.transaction lt
        WHERE le.account.id = :accountId
        AND lt.transactionDate BETWEEN :startDate AND :endDate
        AND le.creditAmount IS NOT NULL
    """)
    BigDecimal sumCreditByAccountIdAndDateRange(
        @Param("accountId") UUID accountId,
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate
    );
}
