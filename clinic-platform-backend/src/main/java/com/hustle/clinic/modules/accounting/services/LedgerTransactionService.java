package com.hustle.clinic.modules.accounting.services;

import com.hustle.clinic.modules.accounting.dto.response.LedgerEntryResponse;
import com.hustle.clinic.modules.accounting.dto.response.LedgerTransactionResponse;
import com.hustle.clinic.modules.accounting.entities.Account;
import com.hustle.clinic.modules.accounting.entities.LedgerEntry;
import com.hustle.clinic.modules.accounting.entities.LedgerTransaction;
import com.hustle.clinic.modules.accounting.enums.LedgerEntrySourceType;
import com.hustle.clinic.modules.accounting.exceptions.DuplicateLedgerTransactionException;
import com.hustle.clinic.modules.accounting.exceptions.UnbalancedLedgerException;
import com.hustle.clinic.modules.accounting.repositories.LedgerTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Ledger Transaction Service - Phase 6.1 General Ledger
 * 
 * CRITICAL SERVICE: Creates double-entry accounting transactions
 * 
 * ULTRA STRICT RULES:
 * 1. Double-entry validation: SUM(debit) MUST equal SUM(credit)
 * 2. Uniqueness validation: (source_type, source_id) MUST be unique
 * 3. Account validation: All accounts MUST exist and be active
 * 4. Atomicity: Transaction + entries saved together (@Transactional)
 * 5. Immutability: NO update/delete methods
 * 
 * Example Usage (in business service):
 * - Invoice issued: createInvoiceIssuedTransaction(invoice)
 * - Payment completed: createPaymentCompletedTransaction(payment)
 * - Settlement reconciled: createInsuranceSettlementTransaction(settlement)
 */
@Service
@Transactional(readOnly = true)
public class LedgerTransactionService {
    
    private static final Logger logger = LoggerFactory.getLogger(LedgerTransactionService.class);
    
    private final LedgerTransactionRepository transactionRepository;
    private final AccountService accountService;
    
    public LedgerTransactionService(
        LedgerTransactionRepository transactionRepository,
        AccountService accountService
    ) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
    }
    
    /**
     * Create ledger transaction with entries
     * 
     * CRITICAL VALIDATIONS:
     * 1. Check (source_type, source_id) uniqueness
     * 2. Validate all accounts exist and are active
     * 3. Validate double-entry balance: total debit == total credit
     * 
     * @param sourceType Source type (INVOICE, PAYMENT, INSURANCE_SETTLEMENT)
     * @param sourceId Source entity ID
     * @param description Human-readable description
     * @param transactionDate Business date
     * @param entrySpecs List of (accountCode, debitAmount, creditAmount) tuples
     * @return Created transaction
     * @throws DuplicateLedgerTransactionException if already exists
     * @throws UnbalancedLedgerException if debit != credit
     */
    @Transactional
    public LedgerTransaction createTransaction(
        LedgerEntrySourceType sourceType,
        UUID sourceId,
        String description,
        Instant transactionDate,
        List<EntrySpec> entrySpecs
    ) {
        // VALIDATION 1: Check uniqueness (prevent double-recording)
        if (transactionRepository.existsBySourceTypeAndSourceId(sourceType, sourceId)) {
            throw new DuplicateLedgerTransactionException(sourceType, sourceId);
        }
        
        // VALIDATION 2: Validate all accounts exist and are active
        List<Account> accounts = new ArrayList<>();
        for (EntrySpec spec : entrySpecs) {
            Account account = accountService.getActiveByCode(spec.accountCode());
            accounts.add(account);
        }
        
        // VALIDATION 3: Calculate totals and validate balance
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        
        for (EntrySpec spec : entrySpecs) {
            if (spec.debitAmount() != null) {
                totalDebit = totalDebit.add(spec.debitAmount());
            }
            if (spec.creditAmount() != null) {
                totalCredit = totalCredit.add(spec.creditAmount());
            }
        }
        
        // CRITICAL: Double-entry accounting REQUIRES debit == credit
        if (totalDebit.compareTo(totalCredit) != 0) {
            String message = String.format(
                "Unbalanced ledger transaction: totalDebit=%s, totalCredit=%s, difference=%s. " +
                "Double-entry accounting requires debit == credit.",
                totalDebit, totalCredit, totalDebit.subtract(totalCredit)
            );
            logger.error(message);
            throw new UnbalancedLedgerException(message);
        }
        
        // CREATE TRANSACTION
        LedgerTransaction transaction = new LedgerTransaction();
        transaction.setSourceType(sourceType);
        transaction.setSourceId(sourceId);
        transaction.setDescription(description);
        transaction.setTransactionDate(transactionDate);
        
        // CREATE ENTRIES
        for (int i = 0; i < entrySpecs.size(); i++) {
            EntrySpec spec = entrySpecs.get(i);
            Account account = accounts.get(i);
            
            LedgerEntry entry = new LedgerEntry();
            entry.setAccount(account);
            entry.setDebitAmount(spec.debitAmount());
            entry.setCreditAmount(spec.creditAmount());
            
            transaction.addEntry(entry);
        }
        
        // SAVE (cascade to entries)
        LedgerTransaction saved = transactionRepository.save(transaction);
        
        logger.info(
            "Created ledger transaction: id={}, sourceType={}, sourceId={}, " +
            "totalDebit={}, totalCredit={}, entriesCount={}",
            saved.getId(), sourceType, sourceId, totalDebit, totalCredit, entrySpecs.size()
        );
        
        return saved;
    }
    
    /**
     * Get transaction by ID
     * 
     * @param id Transaction ID
     * @return Transaction with entries
     */
    public LedgerTransactionResponse getById(UUID id) {
        LedgerTransaction transaction = transactionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Transaction not found: " + id));
        
        return buildResponse(transaction);
    }
    
    /**
     * Get transaction by source (UNIQUE)
     * 
     * @param sourceType Source type
     * @param sourceId Source entity ID
     * @return Transaction with entries, or null if not found
     */
    public LedgerTransactionResponse getBySource(
        LedgerEntrySourceType sourceType,
        UUID sourceId
    ) {
        return transactionRepository.findBySourceTypeAndSourceId(sourceType, sourceId)
            .map(this::buildResponse)
            .orElse(null);
    }
    
    /**
     * Check if transaction exists for source
     * 
     * @param sourceType Source type
     * @param sourceId Source entity ID
     * @return true if exists
     */
    public boolean existsBySource(LedgerEntrySourceType sourceType, UUID sourceId) {
        return transactionRepository.existsBySourceTypeAndSourceId(sourceType, sourceId);
    }
    
    /**
     * Build response DTO from entity
     */
    private LedgerTransactionResponse buildResponse(LedgerTransaction transaction) {
        List<LedgerEntryResponse> entries = transaction.getEntries().stream()
            .map(entry -> new LedgerEntryResponse(
                entry.getAccount().getCode(),
                entry.getAccount().getName(),
                entry.getDebitAmount(),
                entry.getCreditAmount()
            ))
            .toList();
        
        return new LedgerTransactionResponse(
            transaction.getId(),
            transaction.getSourceType(),
            transaction.getSourceId(),
            transaction.getDescription(),
            transaction.getTransactionDate(),
            entries,
            transaction.getCreatedAt()
        );
    }
    
    /**
     * Entry specification for creating ledger entries
     * 
     * EXACTLY ONE of debitAmount OR creditAmount must be non-null
     */
    public record EntrySpec(
        String accountCode,
        BigDecimal debitAmount,   // NULL if credit
        BigDecimal creditAmount   // NULL if debit
    ) {
        public EntrySpec {
            // XOR validation: exactly one must be non-null
            if ((debitAmount == null && creditAmount == null) ||
                (debitAmount != null && creditAmount != null)) {
                throw new IllegalArgumentException(
                    "Exactly ONE of debitAmount OR creditAmount must be non-null"
                );
            }
            
            // Amount validation: must be positive
            BigDecimal amount = debitAmount != null ? debitAmount : creditAmount;
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be positive");
            }
        }
        
        /**
         * Create debit entry spec
         */
        public static EntrySpec debit(String accountCode, BigDecimal amount) {
            return new EntrySpec(accountCode, amount, null);
        }
        
        /**
         * Create credit entry spec
         */
        public static EntrySpec credit(String accountCode, BigDecimal amount) {
            return new EntrySpec(accountCode, null, amount);
        }
    }
}
