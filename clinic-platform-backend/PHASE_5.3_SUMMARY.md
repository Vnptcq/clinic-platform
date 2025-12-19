# PHASE 5.3 – INSURANCE / BHYT CORE SUMMARY

**Status**: ✅ **COMPLETED** - BUILD SUCCESS  
**Date Completed**: December 19, 2025  
**Total Files**: 323 (283 from Phase 5.1-5.2 + 40 new Phase 5.3 files)

---

## CRITICAL ARCHITECTURAL PRINCIPLES

### 1. Insurance as Supplementary Payment Source

- ❌ **KHÔNG** cho Insurance ghi đè `Invoice.total`
- ❌ **KHÔNG** sửa logic Phase 5.1 (Invoice) hoặc Phase 5.2 (Payment)
- ✅ Insurance CHỈ LÀ **MỘT NGUỒN THANH TOÁN PHỤ**, không thay thế Invoice
- ✅ Invoice giữ nguyên `total` = tổng tiền dịch vụ
- ✅ Insurance thêm 2 field: `insuranceAmount` + `patientPayAmount`

### 2. Immutability After Approval

- ❌ **KHÔNG** cho sửa claim sau khi `APPROVED`
- ✅ Claims ở trạng thái `APPROVED` là **IMMUTABLE** (không thể sửa)
- ✅ Chỉ có thể reject/approve claim ở trạng thái `SUBMITTED`

### 3. ONE Claim Per Invoice

- ✅ UNIQUE constraint trên `invoice_id` trong bảng `insurance_claims`
- ✅ Mỗi invoice chỉ được tạo **MỘT** claim duy nhất

### 4. Coverage Rules (No Hardcoding)

- ❌ **KHÔNG** hardcode % bảo hiểm trong code
- ✅ Coverage được lưu trong bảng `insurance_coverages`
- ✅ Hỗ trợ 2 loại: `PERCENTAGE` (0-100%) và `FIXED_AMOUNT`
- ✅ `maxAmountPerService` là ceiling limit

---

## TYPE SYSTEM ARCHITECTURE

### Critical Type Mappings

```
Entity IDs:           UUID (all entities inherit from BaseEntity)
Clinic IDs:          UUID (multi-tenant consistency with Phase 5.1/5.2)
Patient IDs:         UUID (foreign key to Patient entity)
Staff IDs:           UUID (approvedBy, processedBy)
Invoice IDs:         UUID (foreign key to Invoice)
ServiceCatalog IDs:  UUID (coverage linked to ServiceCatalog)
```

### Type System Fixes Applied

During implementation, discovered and fixed architecture mismatch:

- **Initial Design**: Insurance entities used `Long clinicId`
- **Discovery**: Phase 5.1 Invoice/Payment uses `UUID clinicId`
- **Resolution**: Changed ALL Insurance entities/DTOs/repositories/services/controllers to use `UUID clinicId`

---

## FILES CREATED (40 Total)

### Enums (4)

1. `InsurancePolicyStatus.java` - ACTIVE, SUSPENDED, EXPIRED
2. `InsuranceCoverageType.java` - PERCENTAGE, FIXED_AMOUNT
3. `InsuranceClaimStatus.java` - DRAFT, SUBMITTED, APPROVED, REJECTED, PAID
4. `InsurancePaymentStatus.java` - PENDING, PAID, REJECTED

### Entities (5 + 1 Extended)

5. `InsurancePolicy.java` - Bảo hiểm policy của bệnh nhân
6. `InsuranceCoverage.java` - Chi tiết coverage cho từng service
7. `InsuranceClaim.java` - Claim yêu cầu thanh toán bảo hiểm
8. `InsuranceClaimItem.java` - Chi tiết từng dịch vụ được claim
9. `InsurancePayment.java` - Thanh toán bảo hiểm tracking
10. **Extended**: `Invoice.java` - Added `insuranceAmount` + `patientPayAmount` fields

**Key Entity Characteristics**:

- All extend `AuditableEntity` (provides createdAt/createdBy/updatedAt/updatedBy)
- All use `UUID` for primary keys (via BaseEntity)
- All use `UUID clinicId` for multi-tenant scoping
- InsuranceClaim has UNIQUE constraint on `invoice_id`

### DTOs (10)

11. `InsurancePolicyResponse.java` - Policy response with computed `isActiveAndValid`
12. `CreateInsurancePolicyRequest.java` - Create new policy
13. `UpdateInsurancePolicyRequest.java` - Update policy status
14. `AddInsuranceCoverageRequest.java` - Add coverage to policy
15. `InsuranceClaimResponse.java` - Claim response with items list
16. `InsuranceClaimItemResponse.java` - Claim item with coverage details
17. `CreateInsuranceClaimRequest.java` - Create claim from invoice
18. `CreateInsuranceClaimItemRequest.java` - Claim item input
19. `RejectInsuranceClaimRequest.java` - Rejection with reason
20. `ApproveInsuranceClaimRequest.java` - Approval (empty DTO)

**DTO Characteristics**:

- All use Java records (no Lombok)
- All use `UUID clinicId`, `UUID patientId`
- All have Jakarta validation annotations

### Exceptions (8)

21. `InsurancePolicyNotFoundException.java` - Policy not found
22. `InsurancePolicyInactiveException.java` - Policy not active/valid
23. `InsurancePolicyExpiredException.java` - Policy expired
24. `InsuranceClaimNotFoundException.java` - Claim not found
25. `InsuranceClaimImmutableException.java` - Claim cannot be modified
26. `InsuranceClaimNotApprovedException.java` - Claim not approved for payment
27. `InsurancePaymentNotFoundException.java` - Payment not found
28. `InsurancePaymentAlreadyExistsException.java` - Payment already processed

**Exception Characteristics**:

- All extend `RuntimeException`
- Support both `UUID` and `String` constructors
- Include descriptive error messages

### Repositories (5)

29. `InsurancePolicyRepository.java` - Policy CRUD + queries
30. `InsuranceCoverageRepository.java` - Coverage lookup
31. `InsuranceClaimRepository.java` - Claim CRUD + queries
32. `InsuranceClaimItemRepository.java` - Claim items + aggregations
33. `InsurancePaymentRepository.java` - Payment tracking

**Repository Characteristics**:

- All extend `JpaRepository<Entity, UUID>` (UUID as ID type)
- Multi-tenant methods: `findByIdAndClinicId(UUID id, UUID clinicId)`
- Custom queries for business logic

### Mappers (2)

34. `InsurancePolicyMapper.java` - Entity ↔ Response mapping
35. `InsuranceClaimMapper.java` - Entity + Items ↔ Response mapping

**Mapper Characteristics**:

- Both are `@Component` Spring beans
- Use record constructors (`new Response(...)`)
- Access audit fields via getter methods

### Services (3)

36. `InsurancePolicyService.java` - Policy business logic
37. `InsuranceClaimService.java` - Claim creation & approval workflow
38. `InsurancePaymentService.java` - Payment processing via PaymentService

**Service Characteristics**:

- All use `@Transactional` for data integrity
- Multi-tenant scoping on all operations (UUID clinicId)
- InsurancePaymentService integrates with Phase 5.2 PaymentService

### Controllers (3)

39. `InsurancePolicyController.java` - Policy REST API
40. `InsuranceClaimController.java` - Claim REST API
41. `InsurancePaymentController.java` - Payment REST API

**Controller Characteristics**:

- All use `@RestController` + `@RequestMapping`
- Multi-tenant via `@RequestHeader("X-Clinic-Id") UUID clinicId`
- Staff tracking via `@RequestHeader("X-User-Id") UUID userId`
- All IDs are UUID in path variables

### Database Migrations (6)

- `V31__create_insurance_policies.sql` - Insurance policies table
- `V32__create_insurance_coverages.sql` - Coverage rules table
- `V33__create_insurance_claims.sql` - Claims table with UNIQUE(invoice_id)
- `V34__create_insurance_claim_items.sql` - Claim items table
- `V35__create_insurance_payments.sql` - Payment tracking table
- `V36__alter_invoices_add_insurance_fields.sql` - Add insuranceAmount + patientPayAmount to invoices

**Migration Characteristics**:

- All use UUID for primary keys
- All have multi-tenant `clinic_id UUID NOT NULL`
- Proper foreign key constraints
- Audit fields (created_at, created_by, updated_at, updated_by)

---

## WORKFLOW: INSURANCE CLAIM LIFECYCLE

### 1. Create Policy (ACTIVE)

```
POST /api/insurance/policies
- Validate policy number unique per clinic
- Validate date range
- Status: ACTIVE
```

### 2. Add Coverage Rules

```
POST /api/insurance/policies/{id}/coverages
- Link to ServiceCatalog (not MedicalService)
- Type: PERCENTAGE or FIXED_AMOUNT
- maxAmountPerService as ceiling
```

### 3. Create Claim (DRAFT)

```
POST /api/insurance/claims
- ONE claim per invoice (UNIQUE constraint)
- Status: DRAFT
- Calculate coverage for each invoice item:
  * Lookup coverage by policyId + serviceCatalogId
  * Calculate coveredAmount (SNAPSHOT, immutable)
  * Store coverageApplied description
- Set insuranceAmount, patientPayAmount
```

### 4. Submit Claim (SUBMITTED)

```
POST /api/insurance/claims/{id}/submit
- Validate balance: insuranceAmount + patientPayAmount = total
- Status: DRAFT → SUBMITTED
- submittedAt timestamp
```

### 5. Approve or Reject Claim

```
POST /api/insurance/claims/{id}/approve
- Must be SUBMITTED
- Status: SUBMITTED → APPROVED
- approvedAt, approvedBy recorded
- CRITICAL: Update Invoice.insuranceAmount and Invoice.patientPayAmount
- Claim becomes IMMUTABLE

POST /api/insurance/claims/{id}/reject
- Must be SUBMITTED
- Status: SUBMITTED → REJECTED
- rejectedReason stored
```

### 6. Process Insurance Payment (APPROVED → PAID)

```
POST /api/insurance/payments/claims/{id}/pay
- Must be APPROVED
- Create InsurancePayment (PENDING)
- CRITICAL: Call PaymentService.createPayment(method=INSURANCE)
- Complete payment immediately
- Update InsurancePayment to PAID
- Update claim to PAID
- PaymentService auto-updates invoice balance
- If patientPayAmount = 0, invoice auto-transitions to PAID
```

---

## KEY BUSINESS RULES IMPLEMENTED

### Coverage Calculation

```java
// In InsuranceCoverage.java
public BigDecimal calculateCoveredAmount(BigDecimal serviceAmount) {
    BigDecimal coverage = BigDecimal.ZERO;

    if (coverageType == PERCENTAGE) {
        coverage = serviceAmount.multiply(coverageValue)
                               .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    } else if (coverageType == FIXED_AMOUNT) {
        coverage = coverageValue;
    }

    // Apply max limit
    if (maxAmountPerService != null && coverage.compareTo(maxAmountPerService) > 0) {
        coverage = maxAmountPerService;
    }

    // Cannot exceed service amount
    return coverage.min(serviceAmount);
}
```

### Balance Validation

```java
// In InsuranceClaim.java
public boolean isBalanced() {
    if (totalInvoiceAmount == null || insuranceAmount == null || patientPayAmount == null) {
        return false;
    }
    BigDecimal sum = insuranceAmount.add(patientPayAmount);
    return sum.compareTo(totalInvoiceAmount) == 0;
}
```

### Policy Active & Valid Check

```java
// In InsurancePolicy.java
public boolean isActiveAndValid() {
    if (status != ACTIVE) return false;
    LocalDate today = LocalDate.now();
    return !today.isBefore(validFrom) && !today.isAfter(validTo);
}
```

---

## INTEGRATION WITH PHASE 5.1 & 5.2

### 1. Invoice Extended (Phase 5.1)

```java
// Added to Invoice.java
private BigDecimal insuranceAmount = BigDecimal.ZERO;  // Amount paid by insurance
private BigDecimal patientPayAmount = BigDecimal.ZERO; // Amount patient must pay
```

### 2. Payment Integration (Phase 5.2)

- InsurancePaymentService calls `PaymentService.createPayment()`
- PaymentMethod: `INSURANCE` (new enum value)
- PaymentService automatically updates invoice balance
- If balance = 0, invoice auto-transitions to PAID

### 3. ServiceCatalog Dependency

- Insurance coverage linked to `ServiceCatalog` (not MedicalService)
- ServiceCatalog.id is UUID
- Coverage lookup: `findByPolicyIdAndServiceCatalogId(UUID, UUID)`

---

## API ENDPOINTS

### Insurance Policy

- `POST /api/insurance/policies` - Create policy
- `POST /api/insurance/policies/{id}/activate` - Activate policy
- `POST /api/insurance/policies/{id}/suspend` - Suspend policy
- `POST /api/insurance/policies/{id}/coverages` - Add coverage
- `GET /api/insurance/policies/{id}` - Get policy details
- `GET /api/insurance/policies/patient/{patientId}` - Get patient policies

### Insurance Claim

- `POST /api/insurance/claims` - Create claim
- `POST /api/insurance/claims/{id}/submit` - Submit claim
- `POST /api/insurance/claims/{id}/approve` - Approve claim
- `POST /api/insurance/claims/{id}/reject` - Reject claim
- `GET /api/insurance/claims/{id}` - Get claim details
- `GET /api/insurance/claims/invoice/{invoiceId}` - Get claim by invoice

### Insurance Payment

- `POST /api/insurance/payments/claims/{id}/pay` - Process payment

---

## TYPE SYSTEM EVOLUTION & FIXES

### Initial Implementation Issues

1. **Repository Generic Types**: All 5 repositories initially used `JpaRepository<Entity, Long>` instead of `JpaRepository<Entity, UUID>`
2. **ClinicId Type Mismatch**: Insurance entities used `Long clinicId` while Phase 5.1/5.2 used `UUID clinicId`
3. **Staff ID Types**: Controller parameters used `String` for approvedBy/processedBy instead of `UUID`
4. **Record Accessor Syntax**: Initial mapper code used `.getField()` instead of `.field()`

### Fixes Applied (Total: ~30 errors fixed)

1. Changed all 5 repository generic types: `Long` → `UUID`
2. Changed Insurance entity clinicId: `Long` → `UUID`
3. Updated all DTOs: `Long clinicId` → `UUID clinicId`
4. Updated all repository method signatures: `Long clinicId` → `UUID clinicId`
5. Updated all service method signatures: `Long clinicId` → `UUID clinicId`
6. Updated all controller parameters: `Long clinicId` → `UUID clinicId`, `String userId` → `UUID userId`
7. Fixed exception constructor calls: `UUID` → `UUID.toString()` for Phase 5.1 exceptions
8. Fixed lambda final variable issue: captured UUID before lambda expression

### Final Type Consistency

```
✅ All entity IDs: UUID (via BaseEntity)
✅ All clinic IDs: UUID (multi-tenant consistency)
✅ All staff IDs: UUID (approvedBy, processedBy)
✅ All repositories: JpaRepository<Entity, UUID>
✅ All service methods: UUID parameters
✅ All controller parameters: UUID
✅ All exception constructors: Support both UUID and String
```

---

## BUILD STATUS

### Final Compilation

```
[INFO] BUILD SUCCESS
[INFO] Total time: 17.875 s
[INFO] Finished at: 2025-12-19T13:48:18+07:00
```

### File Count

- **Phase 5.1-5.2**: 283 files (Invoice + Payment)
- **Phase 5.3**: 40 new files (Insurance)
- **Total**: 323 files

### Warnings (Non-blocking)

- MapStruct unmapped target properties (expected for audit fields)
- Lombok @SuperBuilder default value warnings (cosmetic)

---

## TESTING RECOMMENDATIONS

### Unit Tests Needed

1. **InsuranceCoverage.calculateCoveredAmount()**

   - Test PERCENTAGE calculations
   - Test FIXED_AMOUNT calculations
   - Test maxAmountPerService ceiling
   - Test amount not exceeding service price

2. **InsuranceClaim.isBalanced()**

   - Test balanced scenarios
   - Test unbalanced scenarios
   - Test null handling

3. **InsurancePolicy.isActiveAndValid()**
   - Test ACTIVE within validity period
   - Test SUSPENDED policy
   - Test EXPIRED policy
   - Test date boundaries

### Integration Tests Needed

1. **Complete Workflow**

   - Create policy → Add coverage → Create claim → Submit → Approve → Pay
   - Verify invoice balance updates
   - Verify claim immutability after approval

2. **Error Scenarios**

   - Duplicate claim on same invoice
   - Modify approved claim
   - Pay unapproved claim
   - Use inactive/expired policy

3. **Multi-tenant Isolation**
   - Verify clinicId scoping on all operations
   - Verify cross-clinic access denied

---

## FUTURE ENHANCEMENTS (Out of Scope for Phase 5.3)

1. **Bulk Operations**

   - Batch claim submission
   - Bulk payment processing

2. **Reporting**

   - Insurance claim statistics
   - Coverage utilization reports
   - Payment reconciliation

3. **Advanced Features**

   - Claim attachments (documents, images)
   - Multi-policy support per patient
   - Pre-authorization workflow
   - Claim appeal process

4. **Integration**
   - External insurance provider APIs
   - Electronic claim submission (BHYT portal)
   - Real-time eligibility check

---

## ARCHITECTURAL DECISIONS LOG

### 1. Why UUID clinicId?

**Decision**: Use UUID instead of Long for clinicId in Phase 5.3  
**Reason**: Phase 5.1/5.2 Invoice/Payment system already uses UUID clinicId. Consistency required for seamless integration.  
**Impact**: Required updating 40 files during implementation to fix type mismatches.

### 2. Why extend AuditableEntity?

**Decision**: Insurance entities extend AuditableEntity (not BaseEntity)  
**Reason**: Need audit trails (createdAt, createdBy, updatedAt, updatedBy) for compliance and tracking.  
**Impact**: All entities inherit UUID id from BaseEntity via AuditableEntity.

### 3. Why link coverage to ServiceCatalog?

**Decision**: Coverage linked to ServiceCatalog, not MedicalService  
**Reason**: ServiceCatalog is the authoritative service definition. MedicalService is per-appointment execution.  
**Impact**: Coverage lookup uses serviceCatalogId from InvoiceItem.

### 4. Why immutable claims after approval?

**Decision**: Claims in APPROVED status cannot be modified  
**Reason**: Once approved, the claim is a financial commitment. Any changes would require audit trail and new claim.  
**Impact**: All update operations check claim status and throw InsuranceClaimImmutableException.

### 5. Why ONE claim per invoice?

**Decision**: UNIQUE constraint on invoice_id  
**Reason**: Business rule - one invoice should have one insurance claim. Multiple claims would complicate reconciliation.  
**Impact**: Database enforces constraint, application validates before creation.

### 6. Why insurance as supplementary payment?

**Decision**: Insurance does not replace invoice total, only adds payment tracking  
**Reason**: Invoice.total must remain source of truth. Insurance just splits payment responsibility.  
**Impact**: Added insuranceAmount + patientPayAmount to Invoice, not modifying total.

---

## CONCLUSION

Phase 5.3 successfully implements a complete Vietnamese BHYT insurance claims system with:

- ✅ 40 new files (enums, entities, DTOs, exceptions, repositories, mappers, services, controllers, migrations)
- ✅ Type-safe architecture with UUID consistency
- ✅ Immutable claims after approval
- ✅ ONE claim per invoice enforcement
- ✅ Flexible coverage rules (no hardcoding)
- ✅ Seamless integration with Phase 5.1 Invoice and Phase 5.2 Payment
- ✅ Multi-tenant scoping throughout
- ✅ Full audit trail with AuditableEntity
- ✅ BUILD SUCCESS with 323 total files

The system is ready for business logic testing and API integration testing.
