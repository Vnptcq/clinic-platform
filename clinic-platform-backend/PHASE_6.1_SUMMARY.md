# Phase 6.1 – General Ledger (Accounting Core) – SUMMARY

**Completion Status**: ✅ BUILD SUCCESS  
**Files Created**: 17 (2 enums, 3 entities, 2 DTOs, 4 exceptions, 3 repositories, 2 services, 1 controller, 3 migrations)  
**Migration Versions**: V39, V40, V41  
**Compiled Files**: 356 source files

---

## I. Objectives

Phase 6.1 implements the **General Ledger**, a double-entry accounting system that:

1. **Records facts from business events** (Invoice, Payment, InsuranceSettlement)
2. **NEVER modifies source entities** (pure observer pattern)
3. **Enforces double-entry accounting**: Total DEBIT == Total CREDIT
4. **Provides APPEND-ONLY immutable ledger** (no updates/deletes)
5. **Supports financial reporting** for Phase 6.2

---

## II. Architecture

### Core Principles

**ULTRA STRICT IMMUTABILITY:**

```
┌─────────────────────────────────────────────────────────────┐
│ Business Events (Source Entities)                          │
│ - Invoice (ISSUED)                                          │
│ - Payment (COMPLETED)                                       │
│ - InsuranceSettlement (RECONCILED)                         │
└────────────────┬────────────────────────────────────────────┘
                 │
                 │ ONE-WAY FLOW (READ-ONLY)
                 │ Ledger NEVER modifies source
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ Ledger System (This Phase)                                 │
│ - LedgerTransaction (header)                               │
│ - LedgerEntry (debit/credit lines)                         │
│ - Account (chart of accounts)                              │
└─────────────────────────────────────────────────────────────┘
```

**UNIQUE Constraint**: One transaction per business event  
`UNIQUE(source_type, source_id)` in `ledger_transactions`

---

## III. Entities

### 1. Account (Chart of Accounts)

**Purpose**: Defines all accounts used in double-entry accounting

**Table**: `accounts`

**Fields**:

```java
UUID id                   // Primary key
String code               // UNIQUE (e.g., "1100", "4100")
String name               // Account name (e.g., "Cash", "Service Revenue")
AccountType type          // ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE
boolean active            // Inactive accounts cannot be used in new transactions
Instant createdAt         // System timestamp
```

**Standard Account Codes** (Seeded in V39):

- **1xxx: ASSET**
  - 1100: Cash
  - 1200: Accounts Receivable
  - 1210: Insurance Receivable
- **2xxx: LIABILITY**
  - 2100: Accounts Payable
- **3xxx: EQUITY**
  - 3100: Retained Earnings
- **4xxx: REVENUE**
  - 4100: Service Revenue
  - 4200: Insurance Revenue
- **5xxx: EXPENSE**
  - 5100: Salaries Expense
  - 5200: Medical Supplies Expense
  - 5300: Utilities Expense

**Business Rules**:

- Code CANNOT be changed after creation
- Type CANNOT be changed (affects balance calculation)
- Account CANNOT be deleted if referenced in ledger_entries
- Active flag can be toggled to prevent new transactions

**Key Methods**:

- `canBeUsed()`: Returns `active` status

---

### 2. LedgerTransaction (Transaction Header)

**Purpose**: Represents ONE business event in double-entry accounting

**Table**: `ledger_transactions`

**Fields**:

```java
UUID id                           // Primary key
LedgerEntrySourceType sourceType  // INVOICE, PAYMENT, INSURANCE_SETTLEMENT, WRITE_OFF
UUID sourceId                     // Source entity ID
String description                // Human-readable description (max 500 chars)
Instant transactionDate           // Business date (NOT system timestamp)
Instant createdAt                 // System timestamp (APPEND-ONLY)
List<LedgerEntry> entries         // Cascade: ALL, orphanRemoval: true
```

**UNIQUE Constraint**: `(source_type, source_id)`  
**CHECK Constraint**: `source_type IN ('INVOICE', 'PAYMENT', 'INSURANCE_SETTLEMENT', 'WRITE_OFF')`

**Indexes**:

- UNIQUE: `(source_type, source_id)`
- `transaction_date`
- `created_at`

**Business Rules**:

- ONE transaction per business event (enforced by UNIQUE constraint)
- APPEND-ONLY: No updates/deletes after creation
- Must have at least 2 entries (minimum: 1 debit, 1 credit)
- SUM(debit) MUST equal SUM(credit) (validated in service layer)

**Key Methods**:

- `addEntry(LedgerEntry)`: Adds entry to transaction and sets bidirectional relationship

---

### 3. LedgerEntry (Transaction Lines)

**Purpose**: Individual debit or credit line in a double-entry transaction

**Table**: `ledger_entries`

**Fields**:

```java
UUID id                        // Primary key
LedgerTransaction transaction  // FK to ledger_transactions (NOT NULL)
Account account                // FK to accounts (NOT NULL)
BigDecimal debitAmount         // NULL if credit (DECIMAL 18,2)
BigDecimal creditAmount        // NULL if debit (DECIMAL 18,2)
Instant createdAt              // System timestamp (APPEND-ONLY)
```

**CRITICAL XOR Constraint**:

```sql
CHECK (
    (debit_amount IS NOT NULL AND credit_amount IS NULL) OR
    (debit_amount IS NULL AND credit_amount IS NOT NULL)
)
```

**CHECK Constraints**:

- `debit_amount >= 0.01` (if not null)
- `credit_amount >= 0.01` (if not null)

**Indexes**:

- `transaction_id`
- `account_id`
- `created_at`

**Business Rules**:

- EXACTLY ONE of debit_amount OR credit_amount must be non-null
- NEVER both, NEVER neither
- APPEND-ONLY: No updates/deletes after creation
- Corrections must be done via reversing entries (future Phase 6.3)

**Key Methods**:

- `isDebit()`: Returns `debitAmount != null && creditAmount == null`
- `isCredit()`: Returns `creditAmount != null && debitAmount == null`
- `getAmount()`: Returns debit or credit amount

---

## IV. Enums

### 1. AccountType

**Values**:

- `ASSET`: Resources owned (Cash, AR, Equipment) – **Debit normal balance**
- `LIABILITY`: Obligations owed (AP, Loans) – **Credit normal balance**
- `EQUITY`: Owner's stake (Capital, Retained Earnings) – **Credit normal balance**
- `REVENUE`: Income earned (Service Revenue, Insurance Revenue) – **Credit normal balance**
- `EXPENSE`: Costs incurred (Salaries, Supplies) – **Debit normal balance**

**Key Methods**:

- `isDebitNormal()`: Returns true for ASSET, EXPENSE
- `isCreditNormal()`: Returns true for LIABILITY, EQUITY, REVENUE

---

### 2. LedgerEntrySourceType

**Values**:

- `INVOICE`: Invoice issued (status = ISSUED)
- `PAYMENT`: Payment completed (status = COMPLETED)
- `INSURANCE_SETTLEMENT`: Settlement reconciled (status = MATCHED/SHORT_PAID/OVER_PAID)
- `WRITE_OFF`: Bad debt/discount adjustment (**Reserved for Phase 6.3**, NOT implemented)

**Key Methods**:

- `isImplemented()`: Returns `this != WRITE_OFF`

---

## V. DTOs

### 1. LedgerEntryResponse

**Java Record**:

```java
public record LedgerEntryResponse(
    String accountCode,
    String accountName,
    BigDecimal debitAmount,   // NULL if credit
    BigDecimal creditAmount   // NULL if debit
) {
    boolean isDebit() { ... }
    boolean isCredit() { ... }
    BigDecimal getAmount() { ... }
}
```

**XOR Rule**: Exactly ONE of debitAmount OR creditAmount is non-null

---

### 2. LedgerTransactionResponse

**Java Record**:

```java
public record LedgerTransactionResponse(
    UUID id,
    LedgerEntrySourceType sourceType,
    UUID sourceId,
    String description,
    Instant transactionDate,
    List<LedgerEntryResponse> entries,
    Instant createdAt
) {
    BigDecimal getTotalDebits() { ... }
    BigDecimal getTotalCredits() { ... }
    boolean isBalanced() { ... }
}
```

**Balance Guarantee**: `SUM(debitAmount) == SUM(creditAmount)` (enforced by service layer)

---

## VI. Service Layer

### 1. AccountService

**READ-ONLY service** for chart of accounts

**Methods**:

#### `getByCode(String code)`

- Find account by code
- Throws `AccountNotFoundException` if not found

#### `getActiveByCode(String code)`

- Find account by code and validate it's active
- Throws `AccountNotFoundException` if not found
- Throws `InactiveAccountException` if inactive

#### `getAllActive()`

- Get all active accounts

#### `exists(String code)`

- Check if account exists

---

### 2. LedgerTransactionService

**CRITICAL SERVICE**: Creates double-entry accounting transactions

**ULTRA STRICT VALIDATIONS**:

1. **Uniqueness**: Check `(source_type, source_id)` uniqueness → Throw `DuplicateLedgerTransactionException`
2. **Account existence**: Validate all accounts exist and are active → Throw `AccountNotFoundException` or `InactiveAccountException`
3. **Double-entry balance**: Validate `SUM(debit) == SUM(credit)` → Throw `UnbalancedLedgerException`

**Methods**:

#### `createTransaction(sourceType, sourceId, description, transactionDate, entrySpecs)`

- Creates ledger transaction with entries
- **@Transactional**: Atomicity for transaction + entries
- **Validation Flow**:
  1. Check uniqueness (prevent double-recording)
  2. Validate all accounts exist and are active
  3. Calculate totals and validate balance
  4. Create transaction and entries
  5. Save (cascade to entries)

**Example Usage** (in business services):

```java
// Invoice issued: DR Accounts Receivable | CR Service Revenue
transactionService.createTransaction(
    LedgerEntrySourceType.INVOICE,
    invoice.getId(),
    "Invoice #INV-2024-001 issued",
    invoice.getIssuedAt(),
    List.of(
        EntrySpec.debit("1200", invoice.getTotal()),    // AR
        EntrySpec.credit("4100", invoice.getTotal())    // Revenue
    )
);

// Payment completed: DR Cash | CR Accounts Receivable
transactionService.createTransaction(
    LedgerEntrySourceType.PAYMENT,
    payment.getId(),
    "Payment #PAY-2024-001 received",
    payment.getCompletedAt(),
    List.of(
        EntrySpec.debit("1100", payment.getAmount()),   // Cash
        EntrySpec.credit("1200", payment.getAmount())   // AR
    )
);

// Insurance settlement: DR Insurance Cash | CR Insurance AR
transactionService.createTransaction(
    LedgerEntrySourceType.INSURANCE_SETTLEMENT,
    settlement.getId(),
    "Insurance settlement for claim #BHYT-2024-001",
    settlement.getReconciledAt(),
    List.of(
        EntrySpec.debit("1100", settlement.getReceivedAmount()),    // Cash
        EntrySpec.credit("1210", settlement.getReceivedAmount())    // Insurance AR
    )
);
```

#### `getById(UUID id)`

- Get transaction by ID
- Returns `LedgerTransactionResponse`

#### `getBySource(sourceType, sourceId)`

- Get transaction by source (UNIQUE)
- Returns `LedgerTransactionResponse` or null

#### `existsBySource(sourceType, sourceId)`

- Check if transaction exists for source

---

### EntrySpec (Inner Record)

**Purpose**: Specification for creating ledger entries

**Java Record**:

```java
public record EntrySpec(
    String accountCode,
    BigDecimal debitAmount,   // NULL if credit
    BigDecimal creditAmount   // NULL if debit
) {
    // XOR validation: exactly one must be non-null
    // Amount validation: must be positive
}
```

**Static Factory Methods**:

- `EntrySpec.debit(accountCode, amount)`: Create debit entry spec
- `EntrySpec.credit(accountCode, amount)`: Create credit entry spec

---

## VII. Controller (READ-ONLY)

### LedgerController

**Base Path**: `/api/v1/ledger`

**CRITICAL**: NO POST/PUT/DELETE endpoints  
Ledger writes ONLY via internal service calls (from business services)

**Endpoints**:

#### 1. GET `/transactions/{id}`

- Get transaction by ID
- **Headers**: `X-Clinic-Id` (multi-tenant)
- **Response**: `LedgerTransactionResponse`

#### 2. GET `/transactions/source/{sourceType}/{sourceId}`

- Get transaction by source (UNIQUE)
- **Example**: `/ledger/transactions/source/INVOICE/{invoice_id}`
- **Headers**: `X-Clinic-Id`
- **Response**: `LedgerTransactionResponse` or 404

#### 3. GET `/transactions/source/{sourceType}/{sourceId}/exists`

- Check if transaction exists for source
- **Headers**: `X-Clinic-Id`
- **Response**: `boolean`

---

## VIII. Repositories

### 1. AccountRepository

**Methods**:

- `findByCode(String code)`: Find account by unique code
- `findByActiveTrue()`: Find all active accounts
- `existsByCode(String code)`: Check if account exists

---

### 2. LedgerTransactionRepository

**Methods**:

- `findBySourceTypeAndSourceId(sourceType, sourceId)`: Find transaction by source (UNIQUE)
- `existsBySourceTypeAndSourceId(sourceType, sourceId)`: Check uniqueness
- `findByTransactionDateBetween(startDate, endDate)`: Find transactions by date range
- `findBySourceType(sourceType)`: Find all transactions by source type

---

### 3. LedgerEntryRepository

**Methods**:

- `findByTransactionId(transactionId)`: Find all entries for a transaction
- `findByAccountId(accountId)`: Find all entries for an account
- `sumDebitByAccountIdAndDateRange(accountId, startDate, endDate)`: Calculate total debits (for balance calculation)
- `sumCreditByAccountIdAndDateRange(accountId, startDate, endDate)`: Calculate total credits (for balance calculation)

---

## IX. Exceptions

### 1. UnbalancedLedgerException

- **Thrown when**: Total debits != total credits
- **Message**: "Unbalanced ledger transaction: totalDebit=X, totalCredit=Y, difference=Z"
- **Severity**: CRITICAL (should NEVER happen if validation works)

### 2. DuplicateLedgerTransactionException

- **Thrown when**: Attempting to create duplicate (source_type, source_id)
- **Message**: "Ledger transaction already exists for source_type=X, source_id=Y"
- **Severity**: HIGH (prevents double-recording)

### 3. AccountNotFoundException

- **Thrown when**: Account code not found
- **Message**: "Account not found: {code}"
- **Severity**: HIGH (configuration error)

### 4. InactiveAccountException

- **Thrown when**: Attempting to use inactive account
- **Message**: "Account is inactive: {code}"
- **Severity**: MEDIUM (business rule enforcement)

---

## X. Database Migrations

### V39\_\_create_accounts.sql

**Table**: `accounts`

**Columns**:

```sql
id              BINARY(16) PRIMARY KEY
code            VARCHAR(20) UNIQUE NOT NULL
name            VARCHAR(100) NOT NULL
type            VARCHAR(20) NOT NULL CHECK (type IN ('ASSET', 'LIABILITY', 'EQUITY', 'REVENUE', 'EXPENSE'))
active          BOOLEAN NOT NULL DEFAULT TRUE
created_at      TIMESTAMP(6) NOT NULL
```

**Indexes**:

- UNIQUE: `code`
- `type`
- `active`

**Seeded Accounts**: 10 standard accounts (Cash, AR, Insurance AR, AP, Retained Earnings, Service Revenue, Insurance Revenue, Salaries, Medical Supplies, Utilities)

---

### V40\_\_create_ledger_transactions.sql

**Table**: `ledger_transactions`

**Columns**:

```sql
id                  BINARY(16) PRIMARY KEY
source_type         VARCHAR(30) NOT NULL CHECK (source_type IN ('INVOICE', 'PAYMENT', 'INSURANCE_SETTLEMENT', 'WRITE_OFF'))
source_id           BINARY(16) NOT NULL
description         VARCHAR(500) NOT NULL
transaction_date    TIMESTAMP(6) NOT NULL
created_at          TIMESTAMP(6) NOT NULL
UNIQUE (source_type, source_id)
```

**Indexes**:

- UNIQUE: `(source_type, source_id)`
- `transaction_date`
- `created_at`

---

### V41\_\_create_ledger_entries.sql

**Table**: `ledger_entries`

**Columns**:

```sql
id              BINARY(16) PRIMARY KEY
transaction_id  BINARY(16) NOT NULL FK → ledger_transactions(id)
account_id      BINARY(16) NOT NULL FK → accounts(id)
debit_amount    DECIMAL(18,2) NULL CHECK (debit_amount IS NULL OR debit_amount >= 0.01)
credit_amount   DECIMAL(18,2) NULL CHECK (credit_amount IS NULL OR credit_amount >= 0.01)
created_at      TIMESTAMP(6) NOT NULL
CHECK ((debit_amount IS NOT NULL AND credit_amount IS NULL) OR (debit_amount IS NULL AND credit_amount IS NOT NULL))
```

**Indexes**:

- `transaction_id`
- `account_id`
- `created_at`

**Foreign Keys**:

- `transaction_id → ledger_transactions(id)`
- `account_id → accounts(id)`

**XOR Constraint**: Exactly ONE of debit_amount OR credit_amount must be non-null

---

## XI. Double-Entry Accounting Rules

### Standard Journal Entries

#### 1. Invoice Issued

```
DR  Accounts Receivable (1200)     invoice.total
CR  Service Revenue (4100)          invoice.total
```

**When**: Invoice status = ISSUED

#### 2. Payment Received

```
DR  Cash (1100)                     payment.amount
CR  Accounts Receivable (1200)     payment.amount
```

**When**: Payment status = COMPLETED

#### 3. Insurance Settlement Reconciled

```
DR  Cash (1100)                             settlement.receivedAmount
CR  Insurance Receivable (1210)            settlement.receivedAmount
```

**When**: InsuranceSettlement status = MATCHED/SHORT_PAID/OVER_PAID

**NOTE**: Only record receivedAmount, NOT expectedAmount (record actual money movement only)

---

## XII. Integration Points (Future Phases)

### Phase 6.1 → Phase 5.x (Business Events)

**Trigger Points** (to be implemented in future):

1. **Invoice Service**:

```java
// After invoice.setStatus(ISSUED)
ledgerTransactionService.createTransaction(
    LedgerEntrySourceType.INVOICE,
    invoice.getId(),
    "Invoice #" + invoice.getInvoiceNumber() + " issued",
    invoice.getIssuedAt(),
    List.of(
        EntrySpec.debit("1200", invoice.getTotal()),
        EntrySpec.credit("4100", invoice.getTotal())
    )
);
```

2. **Payment Service**:

```java
// After payment.setStatus(COMPLETED)
ledgerTransactionService.createTransaction(
    LedgerEntrySourceType.PAYMENT,
    payment.getId(),
    "Payment #" + payment.getReferenceNumber() + " received",
    payment.getCompletedAt(),
    List.of(
        EntrySpec.debit("1100", payment.getAmount()),
        EntrySpec.credit("1200", payment.getAmount())
    )
);
```

3. **Insurance Settlement Service**:

```java
// After settlement.setStatus(MATCHED/SHORT_PAID/OVER_PAID)
ledgerTransactionService.createTransaction(
    LedgerEntrySourceType.INSURANCE_SETTLEMENT,
    settlement.getId(),
    "Insurance settlement for claim #" + claim.getClaimNumber(),
    settlement.getReconciledAt(),
    List.of(
        EntrySpec.debit("1100", settlement.getReceivedAmount()),
        EntrySpec.credit("1210", settlement.getReceivedAmount())
    )
);
```

---

## XIII. Testing Checklist

### Unit Tests

- [ ] **AccountType Enum**

  - [ ] `isDebitNormal()` returns true for ASSET, EXPENSE
  - [ ] `isCreditNormal()` returns true for LIABILITY, EQUITY, REVENUE

- [ ] **LedgerEntrySourceType Enum**

  - [ ] `isImplemented()` returns false for WRITE_OFF

- [ ] **Account Entity**

  - [ ] `canBeUsed()` returns `active` value
  - [ ] `@PrePersist` sets `createdAt`

- [ ] **LedgerTransaction Entity**

  - [ ] `addEntry()` sets bidirectional relationship
  - [ ] `@PrePersist` sets `createdAt`

- [ ] **LedgerEntry Entity**

  - [ ] `isDebit()` returns true when debitAmount != null
  - [ ] `isCredit()` returns true when creditAmount != null
  - [ ] `getAmount()` returns debitAmount or creditAmount

- [ ] **EntrySpec Record**

  - [ ] Constructor throws IllegalArgumentException if both amounts non-null
  - [ ] Constructor throws IllegalArgumentException if both amounts null
  - [ ] Constructor throws IllegalArgumentException if amount <= 0
  - [ ] `EntrySpec.debit()` factory method works
  - [ ] `EntrySpec.credit()` factory method works

- [ ] **AccountService**

  - [ ] `getByCode()` throws AccountNotFoundException if not found
  - [ ] `getActiveByCode()` throws InactiveAccountException if inactive
  - [ ] `getAllActive()` returns only active accounts

- [ ] **LedgerTransactionService**
  - [ ] `createTransaction()` throws DuplicateLedgerTransactionException for duplicate source
  - [ ] `createTransaction()` throws AccountNotFoundException for invalid account
  - [ ] `createTransaction()` throws InactiveAccountException for inactive account
  - [ ] `createTransaction()` throws UnbalancedLedgerException if debit != credit
  - [ ] `createTransaction()` creates transaction and entries atomically
  - [ ] `getBySource()` returns null if not found

### Integration Tests

- [ ] **Database Migrations**

  - [ ] V39: Accounts table created with seeded data
  - [ ] V40: Ledger transactions table with UNIQUE constraint
  - [ ] V41: Ledger entries table with XOR constraint

- [ ] **Repository Tests**

  - [ ] AccountRepository.findByCode() works
  - [ ] LedgerTransactionRepository.findBySourceTypeAndSourceId() enforces uniqueness
  - [ ] LedgerEntryRepository.sumDebitByAccountIdAndDateRange() calculates correctly
  - [ ] LedgerEntryRepository.sumCreditByAccountIdAndDateRange() calculates correctly

- [ ] **Service Integration Tests**

  - [ ] Create simple transaction (1 debit, 1 credit)
  - [ ] Create complex transaction (2 debits, 2 credits)
  - [ ] Verify UNIQUE constraint on (source_type, source_id)
  - [ ] Verify XOR constraint on debit/credit amounts

- [ ] **Controller Integration Tests**
  - [ ] GET /transactions/{id} returns 200 with valid transaction
  - [ ] GET /transactions/source/{type}/{id} returns 200 with valid source
  - [ ] GET /transactions/source/{type}/{id} returns 404 if not found
  - [ ] GET /transactions/source/{type}/{id}/exists returns true/false

### End-to-End Workflow Tests

- [ ] **Invoice → Payment Flow**

  1. Create invoice → Verify ledger transaction (DR AR, CR Revenue)
  2. Record payment → Verify ledger transaction (DR Cash, CR AR)
  3. Verify AR balance = 0 after payment

- [ ] **Insurance Settlement Flow**

  1. Approve claim → Create settlement
  2. Record settlement transaction → Verify ledger transaction (DR Cash, CR Insurance AR)
  3. Verify Insurance AR balance matches receivedAmount

- [ ] **Balance Calculation**
  - [ ] Calculate account balance: (Total Debits - Total Credits) for ASSET/EXPENSE
  - [ ] Calculate account balance: (Total Credits - Total Debits) for LIABILITY/EQUITY/REVENUE

---

## XIV. Technical Highlights

### 1. APPEND-ONLY Pattern

- **Entities**: LedgerTransaction, LedgerEntry have `createdAt` but NO `updatedAt`
- **Repositories**: NO update/delete methods
- **Services**: NO update/delete methods
- **Corrections**: Reserved for Phase 6.3 (reversing entries)

### 2. Double-Entry Validation

```java
BigDecimal totalDebit = entrySpecs.stream()
    .filter(spec -> spec.debitAmount() != null)
    .map(EntrySpec::debitAmount)
    .reduce(BigDecimal.ZERO, BigDecimal::add);

BigDecimal totalCredit = entrySpecs.stream()
    .filter(spec -> spec.creditAmount() != null)
    .map(EntrySpec::creditAmount)
    .reduce(BigDecimal.ZERO, BigDecimal::add);

if (totalDebit.compareTo(totalCredit) != 0) {
    throw new UnbalancedLedgerException("...");
}
```

### 3. XOR Constraint Enforcement

**Database Level**:

```sql
CHECK (
    (debit_amount IS NOT NULL AND credit_amount IS NULL) OR
    (debit_amount IS NULL AND credit_amount IS NOT NULL)
)
```

**Application Level** (EntrySpec constructor):

```java
if ((debitAmount == null && creditAmount == null) ||
    (debitAmount != null && creditAmount != null)) {
    throw new IllegalArgumentException(
        "Exactly ONE of debitAmount OR creditAmount must be non-null"
    );
}
```

### 4. Source Uniqueness Enforcement

**Database Level**:

```sql
UNIQUE (source_type, source_id)
```

**Application Level**:

```java
if (transactionRepository.existsBySourceTypeAndSourceId(sourceType, sourceId)) {
    throw new DuplicateLedgerTransactionException(sourceType, sourceId);
}
```

### 5. Read-Only Controller Pattern

- **NO POST/PUT/DELETE endpoints**
- Ledger writes ONLY via internal service calls from business services
- Controller is for **reporting and reconciliation** only

---

## XV. Future Phases

### Phase 6.2 – Financial Reports (Next)

- Income Statement (Revenue - Expenses)
- Balance Sheet (Assets = Liabilities + Equity)
- Cash Flow Statement
- Trial Balance
- Account Ledger Report

### Phase 6.3 – Adjustments & Write-offs

- Reversing entries (corrections)
- Bad debt write-offs (LedgerEntrySourceType.WRITE_OFF)
- Discount adjustments
- Year-end closing entries

---

## XVI. Summary of Changes

**Module**: `com.hustle.clinic.modules.accounting`

**Files Created** (17):

**Enums** (2):

1. `AccountType.java` - 5 account types with balance direction methods
2. `LedgerEntrySourceType.java` - 4 source types (3 implemented, 1 reserved)

**Entities** (3): 3. `Account.java` - Chart of accounts with active flag 4. `LedgerTransaction.java` - Transaction header with UNIQUE source 5. `LedgerEntry.java` - Transaction lines with XOR constraint

**DTOs** (2): 6. `LedgerEntryResponse.java` - Entry response with balance methods 7. `LedgerTransactionResponse.java` - Transaction response with balance validation

**Exceptions** (4): 8. `UnbalancedLedgerException.java` - Debit != credit validation 9. `DuplicateLedgerTransactionException.java` - Source uniqueness enforcement 10. `AccountNotFoundException.java` - Account code validation 11. `InactiveAccountException.java` - Active account enforcement

**Repositories** (3): 12. `AccountRepository.java` - Chart of accounts queries 13. `LedgerTransactionRepository.java` - Transaction queries with uniqueness check 14. `LedgerEntryRepository.java` - Entry queries with balance calculation

**Services** (2): 15. `AccountService.java` - READ-ONLY account operations 16. `LedgerTransactionService.java` - Transaction creation with ULTRA STRICT validation

**Controllers** (1): 17. `LedgerController.java` - READ-ONLY ledger queries (3 endpoints)

**Migrations** (3):

- V39\_\_create_accounts.sql - Chart of accounts with 10 seeded accounts
- V40\_\_create_ledger_transactions.sql - Transaction header with UNIQUE constraint
- V41\_\_create_ledger_entries.sql - Transaction lines with XOR constraint

**Build Status**: ✅ BUILD SUCCESS (356 files compiled, 0 errors)

---

## XVII. Key Achievements

✅ **APPEND-ONLY Ledger**: No update/delete methods anywhere  
✅ **Double-Entry Validation**: Enforced at service layer with UnbalancedLedgerException  
✅ **Source Uniqueness**: Enforced at database and application layers  
✅ **XOR Constraint**: Enforced at database and application layers  
✅ **Read-Only Pattern**: Ledger NEVER modifies business entities  
✅ **Type Safety**: UUID for IDs, BigDecimal for monetary values  
✅ **Immutability**: Corrections via reversing entries (Phase 6.3)  
✅ **Scalability**: Indexed for fast queries (source, date, account)

---

## XVIII. Next Steps

1. **Phase 6.2 – Financial Reports**: Implement income statement, balance sheet, cash flow
2. **Integration with Phase 5.x**: Add ledger transaction creation to Invoice/Payment/Settlement services
3. **Testing**: Comprehensive unit and integration tests
4. **Performance**: Monitor query performance for large transaction volumes
5. **Phase 6.3 – Adjustments**: Implement reversing entries and write-offs

---

**Phase 6.1 Status**: ✅ **COMPLETE**  
**Next Phase**: Phase 6.2 – Financial Reports (Accounting Layer)
