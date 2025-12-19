package com.hustle.clinic.modules.accounting.services;

import com.hustle.clinic.modules.accounting.entities.Account;
import com.hustle.clinic.modules.accounting.exceptions.AccountNotFoundException;
import com.hustle.clinic.modules.accounting.exceptions.InactiveAccountException;
import com.hustle.clinic.modules.accounting.repositories.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Account Service - Phase 6.1 General Ledger
 * 
 * READ-ONLY service for chart of accounts
 * 
 * NOTE: Accounts are typically seeded via migrations, not created via API
 */
@Service
@Transactional(readOnly = true)
public class AccountService {
    
    private final AccountRepository accountRepository;
    
    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
    
    /**
     * Get account by code
     * 
     * @param code Account code (e.g., "1100")
     * @return Account
     * @throws AccountNotFoundException if not found
     */
    public Account getByCode(String code) {
        return accountRepository.findByCode(code)
            .orElseThrow(() -> new AccountNotFoundException("Account not found: " + code));
    }
    
    /**
     * Get account by code and validate it's active
     * 
     * @param code Account code
     * @return Account
     * @throws AccountNotFoundException if not found
     * @throws InactiveAccountException if inactive
     */
    public Account getActiveByCode(String code) {
        Account account = getByCode(code);
        
        if (!account.isActive()) {
            throw new InactiveAccountException("Account is inactive: " + code);
        }
        
        return account;
    }
    
    /**
     * Get all active accounts
     * 
     * @return List of active accounts
     */
    public List<Account> getAllActive() {
        return accountRepository.findByActiveTrue();
    }
    
    /**
     * Check if account exists
     * 
     * @param code Account code
     * @return true if exists
     */
    public boolean exists(String code) {
        return accountRepository.existsByCode(code);
    }
}
