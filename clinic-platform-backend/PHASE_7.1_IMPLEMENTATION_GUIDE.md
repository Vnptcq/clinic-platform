# PHASE 7.1 – AUTHORIZATION IMPLEMENTATION GUIDE

## 🎯 OBJECTIVE

Implement complete ROLE-BASED & CONTEXTUAL AUTHORIZATION for all 21 controllers in the Clinic Management System.

## ✅ COMPLETED (Checkpoint 1)

### Core Infrastructure (100%)

1. ✅ `CurrentUser.java` - User context with roles and clinic
2. ✅ `SecurityUtils.java` - Authorization helper methods
3. ✅ `ForbiddenException.java` - 403 exception
4. ✅ `ClinicMismatchException.java` - Multi-tenant violation
5. ✅ `RoleViolationException.java` - Role check failure
6. ✅ `GlobalExceptionHandler.java` - Updated with 403 handlers
7. ✅ `JwtAuthenticationFilter.java` - Extracts roles and builds CurrentUser

### Controllers with @PreAuthorize (3/21 = 14%)

1. ✅ `AppointmentController` (12 endpoints) - DONE
2. ✅ `QueueController` (9 endpoints) - DONE
3. ✅ `MedicalRecordController` (13 endpoints) - DONE

---

## 🔨 REMAINING WORK

### Step 1: Add @PreAuthorize to Remaining Controllers (18/21)

#### Import Statement for ALL Controllers

```java
import org.springframework.security.access.prepost.PreAuthorize;
```

---

### 🧪 LabController (/api/v1/lab)

**File**: `src/main/java/com/hustle/clinic/modules/lab/controller/LabController.java`

**Authorization Matrix**:

```java
// CREATE LAB ORDER
@PreAuthorize("hasRole('DOCTOR')")
@PostMapping("/medical-records/{medicalRecordId}/orders")
public ResponseEntity<LabOrderResponse> createLabOrder(...)

// ADD LAB ORDER ITEM
@PreAuthorize("hasRole('DOCTOR')")
@PostMapping("/orders/{labOrderId}/items")
public ResponseEntity<LabOrderItemResponse> addLabOrderItem(...)

// COLLECT SAMPLE (Nurse or Lab Tech)
@PreAuthorize("hasAnyRole('NURSE', 'LAB_TECHNICIAN')")
@PostMapping("/orders/{labOrderId}/collect")
public ResponseEntity<LabOrderResponse> collectSample(...)

// PROCESS LAB ORDER (Lab Tech only)
@PreAuthorize("hasRole('LAB_TECHNICIAN')")
@PostMapping("/orders/{labOrderId}/process")
public ResponseEntity<LabOrderResponse> processLabOrder(...)

// COMPLETE LAB ORDER (Lab Tech only)
@PreAuthorize("hasRole('LAB_TECHNICIAN')")
@PostMapping("/orders/{labOrderId}/complete")
public ResponseEntity<LabOrderResponse> completeLabOrder(...)

// VERIFY LAB ORDER (Doctor only - CRITICAL!)
@PreAuthorize("hasRole('DOCTOR')")
@PostMapping("/orders/{labOrderId}/verify")
public ResponseEntity<LabOrderResponse> verifyLabOrder(...)

// ENTER LAB RESULT (Lab Tech only)
@PreAuthorize("hasRole('LAB_TECHNICIAN')")
@PostMapping("/order-items/{labOrderItemId}/results")
public ResponseEntity<LabResultResponse> enterLabResult(...)

// UPDATE LAB RESULT (Lab Tech only, before verification)
@PreAuthorize("hasRole('LAB_TECHNICIAN')")
@PutMapping("/results/{labResultId}")
public ResponseEntity<LabResultResponse> updateLabResult(...)

// VERIFY LAB RESULT (Doctor only - CRITICAL!)
@PreAuthorize("hasRole('DOCTOR')")
@PostMapping("/results/{labResultId}/verify")
public ResponseEntity<LabResultResponse> verifyLabResult(...)

// ALL READ OPERATIONS
@PreAuthorize("isAuthenticated()")
@GetMapping("/orders/{labOrderId}")
@GetMapping("/medical-records/{medicalRecordId}/orders")
@GetMapping("/order-items/{labOrderItemId}")
@GetMapping("/order-items/{labOrderItemId}/results")
@GetMapping("/results/{labResultId}")
```

---

### 💊 PrescriptionController (/api/v1/prescriptions)

**File**: `src/main/java/com/hustle/clinic/modules/prescription/controller/PrescriptionController.java`

**Authorization Matrix**:

```java
// CREATE PRESCRIPTION (Doctor only)
@PreAuthorize("hasRole('DOCTOR')")
@PostMapping
public ResponseEntity<PrescriptionResponse> createPrescription(...)

// UPDATE PRESCRIPTION (Doctor only, before issued)
@PreAuthorize("hasRole('DOCTOR')")
@PutMapping("/{id}")
public ResponseEntity<PrescriptionResponse> updatePrescription(...)

// ISSUE PRESCRIPTION (Doctor only - makes immutable)
@PreAuthorize("hasRole('DOCTOR')")
@PostMapping("/{id}/issue")
public ResponseEntity<PrescriptionResponse> issuePrescription(...)

// DISPENSE PRESCRIPTION (Pharmacist only - CRITICAL!)
@PreAuthorize("hasRole('PHARMACIST')")
@PostMapping("/{id}/dispense")
public ResponseEntity<PrescriptionResponse> dispensePrescription(...)

// CANCEL PRESCRIPTION (Doctor only)
@PreAuthorize("hasRole('DOCTOR')")
@PostMapping("/{id}/cancel")
public ResponseEntity<PrescriptionResponse> cancelPrescription(...)

// ADD PRESCRIPTION ITEM (Doctor only, before issued)
@PreAuthorize("hasRole('DOCTOR')")
@PostMapping("/{prescriptionId}/items")
public ResponseEntity<PrescriptionItemResponse> addPrescriptionItem(...)

// DELETE PRESCRIPTION ITEM (Doctor only, before issued)
@PreAuthorize("hasRole('DOCTOR')")
@DeleteMapping("/items/{itemId}")
public ResponseEntity<Void> deletePrescriptionItem(...)

// ALL READ OPERATIONS
@PreAuthorize("isAuthenticated()")
@GetMapping("/{id}")
@GetMapping("/medical-records/{medicalRecordId}")
@GetMapping("/{prescriptionId}/items")
```

---

### 💰 InvoiceController (/api/v1/invoices)

**File**: `src/main/java/com/hustle/clinic/modules/billing/controller/InvoiceController.java`

**Authorization Matrix**:

```java
// CREATE INVOICE (Cashier only)
@PreAuthorize("hasRole('CASHIER')")
@PostMapping
public ResponseEntity<InvoiceResponse> createInvoice(...)

// ISSUE INVOICE (Cashier only - makes immutable)
@PreAuthorize("hasRole('CASHIER')")
@PostMapping("/{id}/issue")
public ResponseEntity<InvoiceResponse> issueInvoice(...)

// CANCEL INVOICE (Cashier only)
@PreAuthorize("hasRole('CASHIER')")
@PostMapping("/{id}/cancel")
public ResponseEntity<InvoiceResponse> cancelInvoice(...)

// ADD INVOICE ITEM (Cashier only, before issued)
@PreAuthorize("hasRole('CASHIER')")
@PostMapping("/{invoiceId}/items")
public ResponseEntity<InvoiceItemResponse> addInvoiceItem(...)

// DELETE INVOICE ITEM (Cashier only, before issued)
@PreAuthorize("hasRole('CASHIER')")
@DeleteMapping("/items/{itemId}")
public ResponseEntity<Void> deleteInvoiceItem(...)

// ALL READ OPERATIONS
@PreAuthorize("isAuthenticated()")
@GetMapping("/{id}")
@GetMapping(params = "patientId")
@GetMapping(params = "status")
```

---

### 💳 PaymentController (/api/v1/payments)

**File**: `src/main/java/com/hustle/clinic/modules/billing/controller/PaymentController.java`

**Authorization Matrix**:

```java
// CREATE PAYMENT (Cashier only)
@PreAuthorize("hasRole('CASHIER')")
@PostMapping
public ResponseEntity<PaymentResponse> createPayment(...)

// COMPLETE PAYMENT (Cashier only)
@PreAuthorize("hasRole('CASHIER')")
@PostMapping("/{id}/complete")
public ResponseEntity<PaymentResponse> completePayment(...)

// REFUND PAYMENT (Cashier only)
@PreAuthorize("hasRole('CASHIER')")
@PostMapping("/{id}/refund")
public ResponseEntity<PaymentResponse> refundPayment(...)

// ALL READ OPERATIONS
@PreAuthorize("isAuthenticated()")
@GetMapping("/{id}")
@GetMapping("/invoices/{invoiceId}")
```

---

### 👤 PatientController (/api/v1/patients)

**File**: `src/main/java/com/hustle/clinic/modules/patient/controller/PatientController.java`

**Authorization Matrix**:

```java
// CREATE PATIENT (Receptionist only)
@PreAuthorize("hasRole('RECEPTIONIST')")
@PostMapping
public ResponseEntity<PatientResponse> createPatient(...)

// UPDATE PATIENT (Receptionist only)
@PreAuthorize("hasRole('RECEPTIONIST')")
@PutMapping("/{id}")
public ResponseEntity<PatientResponse> updatePatient(...)

// DELETE PATIENT (Receptionist only)
@PreAuthorize("hasRole('RECEPTIONIST')")
@DeleteMapping("/{id}")
public ResponseEntity<Void> deletePatient(...)

// LINK USER TO PATIENT (Receptionist only)
@PreAuthorize("hasRole('RECEPTIONIST')")
@PostMapping("/{id}/link-user")
public ResponseEntity<Void> linkUserToPatient(...)

// ALL READ OPERATIONS
@PreAuthorize("isAuthenticated()")
@GetMapping("/{id}")
@GetMapping
@GetMapping("/user/{userId}")
```

---

### 👨‍⚕️ StaffController (/api/v1/staff)

**File**: `src/main/java/com/hustle/clinic/modules/staff/controller/StaffController.java`

**Authorization Matrix**:

```java
// ALL STAFF OPERATIONS (Admin only)
@PreAuthorize("hasRole('ADMIN_STAFF')")
@PostMapping("/doctors")
@PostMapping("/nurses")
@PutMapping("/{id}")
@DeleteMapping("/{id}")

// READ OPERATIONS (Authenticated)
@PreAuthorize("isAuthenticated()")
@GetMapping("/{id}")
@GetMapping
@GetMapping("/clinic/{clinicId}")
```

---

### 🏥 ClinicController, DepartmentController, RoomController

**Authorization Matrix**:

```java
// ALL CLINIC CONFIGURATION OPERATIONS (Admin only)
@PreAuthorize("hasRole('ADMIN_STAFF')")
// All POST, PUT, DELETE operations

// READ OPERATIONS (Authenticated)
@PreAuthorize("isAuthenticated()")
// All GET operations
```

---

### Insurance Controllers (InsuranceClaimController, InsurancePolicyController, etc.)

**Authorization Matrix**:

```java
// WRITE OPERATIONS (Cashier only)
@PreAuthorize("hasRole('CASHIER')")
// All POST, PUT, DELETE operations

// READ OPERATIONS (Authenticated)
@PreAuthorize("isAuthenticated()")
// All GET operations
```

---

### ServiceCatalogController

**Authorization Matrix**:

```java
// WRITE OPERATIONS (Admin only)
@PreAuthorize("hasRole('ADMIN_STAFF')")
// All POST, PUT, DELETE operations

// READ OPERATIONS (Authenticated)
@PreAuthorize("isAuthenticated()")
// All GET operations
```

---

## Step 2: Service-Level Authorization

### Critical Service Methods Needing Authorization

#### 1. MedicalRecordService.finalizeMedicalRecord()

```java
public MedicalRecordResponse finalizeMedicalRecord(UUID clinicId, UUID recordId, UUID userId) {
    // Authorization checks
    CurrentUser currentUser = SecurityUtils.getCurrentUser();
    currentUser.requireRole("DOCTOR");

    MedicalRecord record = // ... load record
    SecurityUtils.requireSameClinic(record.getClinicId());

    // Business logic
    // ...
}
```

#### 2. LabOrderService.verifyLabOrder()

```java
public LabOrderResponse verifyLabOrder(UUID clinicId, UUID labOrderId, UUID userId) {
    // Authorization checks
    CurrentUser currentUser = SecurityUtils.getCurrentUser();
    currentUser.requireRole("DOCTOR");  // CRITICAL - only Doctor can verify

    LabOrder labOrder = // ... load order
    SecurityUtils.requireSameClinic(labOrder.getClinicId());

    // Business logic
    // ...
}
```

#### 3. LabResultService.verifyLabResult()

```java
public LabResultResponse verifyLabResult(UUID clinicId, UUID labResultId, UUID userId) {
    // Authorization checks
    CurrentUser currentUser = SecurityUtils.getCurrentUser();
    currentUser.requireRole("DOCTOR");  // CRITICAL - only Doctor can verify

    LabResult labResult = // ... load result
    SecurityUtils.requireSameClinic(labResult.getClinicId());

    // Business logic
    // ...
}
```

#### 4. PrescriptionDispenseService.dispense()

```java
public PrescriptionResponse dispensePrescription(UUID clinicId, UUID prescriptionId, UUID userId) {
    // Authorization checks
    CurrentUser currentUser = SecurityUtils.getCurrentUser();
    currentUser.requireRole("PHARMACIST");  // CRITICAL - only Pharmacist can dispense

    Prescription prescription = // ... load prescription
    SecurityUtils.requireSameClinic(prescription.getClinicId());

    if (prescription.getStatus() != PrescriptionStatus.ISSUED) {
        throw new ValidationException("Prescription must be ISSUED before dispensing");
    }

    // Business logic
    // ...
}
```

#### 5. PaymentService.createPayment()

```java
public PaymentResponse createPayment(UUID clinicId, CreatePaymentRequest request) {
    // Authorization checks
    CurrentUser currentUser = SecurityUtils.getCurrentUser();
    currentUser.requireRole("CASHIER");
    SecurityUtils.requireSameClinic(clinicId);

    Invoice invoice = // ... load invoice
    if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
        throw new ValidationException("Cannot create payment for cancelled invoice");
    }

    // Business logic
    // ...
}
```

---

## Step 3: Multi-Tenant Enforcement Pattern

### Pattern for ALL Write Operations

```java
public SomeResponse someWriteOperation(UUID clinicId, SomeRequest request) {
    // 1. Get current user
    CurrentUser currentUser = SecurityUtils.getCurrentUser();

    // 2. Validate clinic context (multi-tenant isolation)
    SecurityUtils.requireSameClinic(clinicId);

    // 3. Validate role if needed
    currentUser.requireRole("SOME_ROLE");

    // 4. Business logic
    // ...
}
```

### Exception: ADMIN_STAFF Cross-Clinic Access

```java
public SomeResponse someAdminOperation(UUID clinicId, SomeRequest request) {
    CurrentUser currentUser = SecurityUtils.getCurrentUser();

    // Admin can access across clinics
    SecurityUtils.requireSameClinicOrAdmin(clinicId);

    // Business logic
    // ...
}
```

---

## Step 4: Field-Level Authorization (Response Filtering)

### Approach: Role-Based DTOs

#### Example: MedicalRecordResponse Filtering

```java
public MedicalRecordResponse getMedicalRecordById(UUID clinicId, UUID id) {
    MedicalRecord record = // ... load record
    CurrentUser currentUser = SecurityUtils.getCurrentUser();

    MedicalRecordResponse response = mapper.toResponse(record);

    // Filter fields based on role
    if (currentUser.hasRole("NURSE")) {
        response.setBillingTotal(null);  // Nurse cannot see billing
    }

    if (currentUser.hasRole("LAB_TECHNICIAN")) {
        response.setDiagnosis(null);  // Lab tech cannot see diagnosis
    }

    if (currentUser.hasRole("CASHIER")) {
        response.setDiagnosis(null);  // Cashier cannot see diagnosis
        response.setLabResults(null);  // Cashier cannot see lab details
    }

    return response;
}
```

---

## Step 5: Unit Tests

### Test Structure for Authorization

```java
@Test
@WithMockUser(roles = {"DOCTOR"})
void testCreateMedicalRecord_withDoctorRole_shouldSucceed() {
    // Arrange
    CreateMedicalRecordRequest request = // ...

    // Act
    MedicalRecordResponse response = controller.createMedicalRecord(clinicId, userId, request);

    // Assert
    assertNotNull(response);
}

@Test
@WithMockUser(roles = {"NURSE"})
void testCreateMedicalRecord_withNurseRole_shouldThrowForbidden() {
    // Arrange
    CreateMedicalRecordRequest request = // ...

    // Act & Assert
    assertThrows(AccessDeniedException.class, () -> {
        controller.createMedicalRecord(clinicId, userId, request);
    });
}

@Test
@WithMockUser(roles = {"DOCTOR"})
void testVerifyLabResult_withDifferentClinic_shouldThrowClinicMismatch() {
    // Arrange
    UUID differentClinicId = UUID.randomUUID();

    // Act & Assert
    assertThrows(ClinicMismatchException.class, () -> {
        labOrderService.verifyLabOrder(differentClinicId, labOrderId, userId);
    });
}
```

---

## ✅ DONE CRITERIA

Phase 7.1 is COMPLETE when:

1. ✅ All 21 controllers have @PreAuthorize annotations
2. ✅ All state-changing service methods enforce role + clinic validation
3. ✅ Unauthorized requests return HTTP 401
4. ✅ Forbidden requests return HTTP 403
5. ✅ Cross-clinic access blocked (except ADMIN_STAFF)
6. ✅ Field-level filtering implemented for sensitive data
7. ✅ Unit test coverage ≥ 80% for authorization logic

---

## 🚨 CRITICAL REMINDERS

1. **Lab verification endpoints**: MUST enforce DOCTOR role (NOT LAB_TECHNICIAN)
2. **Prescription dispense**: MUST enforce PHARMACIST role (NOT DOCTOR)
3. **Service-level checks**: @PreAuthorize alone is NOT enough (controller only)
4. **Multi-tenant**: EVERY write operation must validate clinic context
5. **NO bypasses**: Never rely on frontend to enforce permissions
6. **Role names**: Match StaffType enum exactly (DOCTOR, NURSE, etc.)
7. **Spring Security**: Use `hasRole('DOCTOR')` NOT `hasRole('ROLE_DOCTOR')`

---

_Complete this guide to finish Phase 7.1 authorization implementation_
