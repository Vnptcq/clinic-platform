package com.hustle.clinic.modules.accounting.repositories;

import com.hustle.clinic.modules.accounting.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Account Repository - Phase 6.1 General Ledger
 * 
 * READ-ONLY operations for chart of accounts
 * 
 * NOTE: Accounts are typically seeded via migrations, not created via API
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {
    
    /**
     * Find account by unique code
     * 
     * @param code Account code (e.g., "1100", "4100")
     * @return Optional account
     */
    Optional<Account> findByCode(String code);
    
    /**
     * Find all active accounts
     * 
     * @return List of active accounts
     */
    List<Account> findByActiveTrue();
    
    /**
     * Check if account exists by code
     * 
     * @param code Account code
     * @return true if exists
     */
    boolean existsByCode(String code);
}
