# PHASE 7.1 – AUTHORIZATION CORE IMPLEMENTATION PROGRESS

## ✅ COMPLETED TASKS

### 1. Security & Authorization Core Classes (COMPLETED)

#### A. CurrentUser.java

**Location**: `com.hustle.clinic.common.security.CurrentUser`

**Features**:

- Wrapper for authenticated user with userId, username, clinicId, staffId, roles
- Helper methods:
  - `hasRole(String role)` - Check single role
  - `hasAnyRole(String... roles)` - Check multiple roles
  - `requireRole(String role)` - Throws RoleViolationException if not authorized
  - `requireAnyRole(String... roles)` - Throws exception if missing all roles
  - `isAdmin()` - Check for ADMIN_STAFF role

#### B. SecurityUtils.java

**Location**: `com.hustle.clinic.common.security.SecurityUtils`

**Features**:

- Static utility methods for authorization
- `getCurrentUser()` - Get CurrentUser from SecurityContext
- `requireRole(String role)` - Service-layer role validation
- `requireAnyRole(String... roles)` - Multi-role validation
- `requireSameClinic(UUID entityClinicId)` - Multi-tenant validation
- `requireSameClinicOrAdmin(UUID entityClinicId)` - Admin bypass for cross-clinic access
- `hasRole(String role)` / `hasAnyRole(String... roles)` - Safe role checking
- `getCurrentClinicId()` / `getCurrentUserId()` - Context accessors

### 2. Authorization Exceptions (COMPLETED)

#### A. ForbiddenException

**HTTP Status**: 403 Forbidden
**Usage**: Generic permission denial

#### B. ClinicMismatchException

**HTTP Status**: 403 Forbidden
**Usage**: Multi-tenant isolation violation (user tries to access entity from different clinic)

#### C. RoleViolationException

**HTTP Status**: 403 Forbidden
**Usage**: User lacks required role (e.g., DOCTOR, NURSE)

#### D. UnauthorizedException (EXISTING - REUSED)

**HTTP Status**: 401 Unauthorized
**Usage**: User not authenticated

#### E. GlobalExceptionHandler (UPDATED)

Added exception handlers for:

- `ForbiddenException` → 403
- `RoleViolationException` → 403
- `ClinicMismatchException` → 403

### 3. JWT Authentication Filter (UPDATED)

**File**: `JwtAuthenticationFilter.java`

**Changes**:

- Extracts roles from JWT claims
- Extracts clinicId from `X-Clinic-Id` header
- Builds `CurrentUser` object with userId, username, clinicId, roles
- Sets CurrentUser as authentication principal (replaces string userId)
- Creates Spring Security authorities with `ROLE_` prefix

**TODO**: Load staffId from database (User → Staff lookup by clinicId)

### 4. Controller-Level Authorization (@PreAuthorize)

#### ✅ AppointmentController (12 endpoints) - COMPLETED

| Endpoint                               | Method                   | Role Required     |
| -------------------------------------- | ------------------------ | ----------------- |
| `POST /api/appointments`               | createAppointment        | RECEPTIONIST      |
| `GET /api/appointments/{id}`           | getAppointmentById       | isAuthenticated() |
| `GET /api/appointments`                | getAllAppointments       | isAuthenticated() |
| `GET /api/appointments/patient/{id}`   | getAppointmentsByPatient | isAuthenticated() |
| `GET /api/appointments/doctor/{id}`    | getAppointmentsByDoctor  | isAuthenticated() |
| `GET /api/appointments/date/{date}`    | getAppointmentsByDate    | isAuthenticated() |
| `PUT /api/appointments/{id}`           | updateAppointment        | RECEPTIONIST      |
| `POST /api/appointments/{id}/check-in` | checkInAppointment       | RECEPTIONIST      |
| `POST /api/appointments/{id}/start`    | startAppointment         | DOCTOR            |
| `POST /api/appointments/{id}/complete` | completeAppointment      | DOCTOR            |
| `POST /api/appointments/{id}/cancel`   | cancelAppointment        | RECEPTIONIST      |
| `DELETE /api/appointments/{id}`        | deleteAppointment        | RECEPTIONIST      |

#### ✅ QueueController (9 endpoints) - COMPLETED

| Endpoint                              | Method                  | Role Required       |
| ------------------------------------- | ----------------------- | ------------------- |
| `GET /api/queues/{id}`                | getQueueById            | isAuthenticated()   |
| `GET /api/queues/appointment/{id}`    | getQueueByAppointmentId | isAuthenticated()   |
| `GET /api/queues/date/{date}`         | getQueuesByDate         | isAuthenticated()   |
| `GET /api/queues/date/{date}/waiting` | getWaitingQueuesByDate  | isAuthenticated()   |
| `POST /api/queues/{id}/call`          | callQueue               | NURSE, RECEPTIONIST |
| `POST /api/queues/{id}/serve`         | startServing            | DOCTOR              |
| `POST /api/queues/{id}/complete`      | completeQueue           | DOCTOR              |
| `POST /api/queues/{id}/skip`          | skipQueue               | NURSE, RECEPTIONIST |
| `PATCH /api/queues/{id}/notes`        | updateQueueNotes        | NURSE, RECEPTIONIST |

#### ✅ MedicalRecordController (13 endpoints) - COMPLETED

| Endpoint                                        | Method                     | Role Required     |
| ----------------------------------------------- | -------------------------- | ----------------- |
| `POST /api/v1/medical-records`                  | createMedicalRecord        | DOCTOR            |
| `PUT /api/v1/medical-records/{id}`              | updateMedicalRecord        | DOCTOR            |
| `POST /api/v1/medical-records/{id}/finalize`    | finalizeMedicalRecord      | DOCTOR            |
| `GET /api/v1/medical-records/{id}`              | getMedicalRecordById       | isAuthenticated() |
| `GET /api/v1/medical-records/patient/{id}`      | getMedicalRecordsByPatient | isAuthenticated() |
| `GET /api/v1/medical-records/doctor/{id}`       | getMedicalRecordsByDoctor  | isAuthenticated() |
| `DELETE /api/v1/medical-records/{id}`           | deleteMedicalRecord        | DOCTOR            |
| `POST /api/v1/medical-records/{id}/services`    | addServiceToRecord         | DOCTOR            |
| `GET /api/v1/medical-records/{id}/services`     | getServicesForRecord       | isAuthenticated() |
| `DELETE /api/v1/medical-records/services/{id}`  | removeServiceFromRecord    | DOCTOR            |
| `POST /api/v1/medical-records/{id}/attachments` | addAttachmentToRecord      | DOCTOR            |
| `GET /api/v1/medical-records/{id}/attachments`  | getAttachmentsForRecord    | isAuthenticated() |

---

## ⏳ PENDING TASKS

### 5. Remaining Controllers (@PreAuthorize) - IN PROGRESS

#### ❌ LabController (15+ endpoints) - NOT STARTED

Required roles:

- `createLabOrder` → DOCTOR
- `collectSample` → NURSE, LAB_TECHNICIAN
- `processSample`, `completeOrder` → LAB_TECHNICIAN
- `verifyOrder`, `verifyResult` → DOCTOR (CRITICAL - only Doctor can verify)
- `enterResult`, `updateResult` → LAB_TECHNICIAN
- Read operations → isAuthenticated()

#### ❌ PrescriptionController (8+ endpoints) - NOT STARTED

Required roles:

- `createPrescription`, `issuePrescription` → DOCTOR
- `dispensePrescription` → PHARMACIST (CRITICAL)
- `cancelPrescription` → DOCTOR
- Read operations → isAuthenticated()

#### ❌ InvoiceController (8+ endpoints) - NOT STARTED

Required roles:

- `createInvoice`, `issueInvoice`, `cancelInvoice` → CASHIER
- Read operations → isAuthenticated()

#### ❌ PaymentController (6+ endpoints) - NOT STARTED

Required roles:

- `createPayment`, `completePayment`, `refundPayment` → CASHIER
- Read operations → isAuthenticated()

#### ❌ PatientController (7 endpoints) - NOT STARTED

Required roles:

- `createPatient`, `updatePatient`, `deletePatient` → RECEPTIONIST
- `linkUserToPatient` → RECEPTIONIST
- Read operations → isAuthenticated()

#### ❌ StaffController (ADMIN endpoints) - NOT STARTED

Required roles:

- ALL staff management → ADMIN_STAFF

#### ❌ ClinicController, DepartmentController, RoomController - NOT STARTED

Required roles:

- ALL clinic configuration → ADMIN_STAFF

### 6. Service-Level Authorization - NOT STARTED

#### ❌ MedicalRecordService

Required validations in:

- `finalizeMedicalRecord()`:
  - Require role: DOCTOR
  - Appointment.clinicId == user.clinicId
  - Doctor must belong to that clinic

#### ❌ LabOrderService

Required validations in:

- `collectSample()`:
  - Require role: NURSE or LAB_TECHNICIAN
  - Same clinic validation
- `verifyResult()`:
  - Require role: DOCTOR (CRITICAL - NOT lab technician)
  - Same clinic validation

#### ❌ PrescriptionDispenseService

Required validations in:

- `dispense()`:
  - Require role: PHARMACIST
  - Prescription.status == ISSUED
  - Same clinic validation

#### ❌ PaymentService

Required validations in:

- `createPayment()`:
  - Require role: CASHIER
  - Invoice.status != CANCELLED
  - Same clinic validation

### 7. Field-Level Authorization (Response Filtering) - NOT STARTED

**Rules**:

- NURSE: Cannot see billing totals, invoice/payment details
- LAB_TECHNICIAN: Cannot see diagnosis
- PHARMACIST: Cannot see full medical record
- CASHIER: Cannot see diagnosis, lab details

**Implementation approach**:

- Different DTOs for different roles
- OR conditional mapping in Mapper using `SecurityUtils.getCurrentUser()`
- ❌ NOT @JsonIgnore (static filtering not allowed)

### 8. Multi-Tenant Enforcement (MANDATORY) - NOT STARTED

For EVERY write operation:

- `entity.clinicId MUST == currentUser.clinicId`
- Exceptions: ADMIN_STAFF (global access)

### 9. Unit Tests - NOT STARTED

Required test coverage:

- Service authorization (ForbiddenException thrown)
- Role mismatch scenarios
- Clinic mismatch scenarios
- Integration tests for HTTP 401/403 responses

**Coverage expectation**: ≥ 80% for authorization logic

---

## 📊 PROGRESS SUMMARY

| Task Category               | Status         | Progress               |
| --------------------------- | -------------- | ---------------------- |
| Security Core Classes       | ✅ COMPLETE    | 100%                   |
| Authorization Exceptions    | ✅ COMPLETE    | 100%                   |
| JWT Filter Update           | ✅ COMPLETE    | 100%                   |
| Controller @PreAuthorize    | ⏳ IN PROGRESS | 25% (3/12 controllers) |
| Service-Level Authorization | ❌ NOT STARTED | 0%                     |
| Field-Level Authorization   | ❌ NOT STARTED | 0%                     |
| Multi-Tenant Enforcement    | ❌ NOT STARTED | 0%                     |
| Unit Tests                  | ❌ NOT STARTED | 0%                     |

**Overall Phase 7.1 Progress**: ~30%

---

## 🔥 CRITICAL GAPS REMAINING

1. **LabController verification endpoints** - MUST enforce DOCTOR role (NOT LAB_TECHNICIAN)
2. **PrescriptionController dispense endpoint** - MUST enforce PHARMACIST role
3. **Service-level authorization** - Controller @PreAuthorize is NOT enough (coarse-grained only)
4. **Clinic context validation** - No enforcement of multi-tenant isolation yet
5. **Field-level security** - No role-based response filtering

---

## 🚀 NEXT IMMEDIATE STEPS

1. Add @PreAuthorize to LabController (15+ endpoints)
2. Add @PreAuthorize to PrescriptionController (8+ endpoints)
3. Add @PreAuthorize to InvoiceController (8+ endpoints)
4. Add @PreAuthorize to PaymentController (6+ endpoints)
5. Add @PreAuthorize to PatientController (7 endpoints)
6. Add @PreAuthorize to Staff/Clinic/Department/Room controllers (ADMIN_STAFF only)
7. Implement service-level authorization in critical services
8. Create unit tests for authorization logic

---

## ⚠️ IMPORTANT NOTES

- **StaffId lookup**: Currently NULL in CurrentUser - need to implement User → Staff lookup by clinicId
- **Role names**: Must match StaffType enum values (DOCTOR, NURSE, RECEPTIONIST, LAB_TECHNICIAN, PHARMACIST, CASHIER, ADMIN_STAFF)
- **Spring Security roles**: Prefixed with `ROLE_` in authorities (e.g., `ROLE_DOCTOR`)
- **@PreAuthorize syntax**: Use `hasRole('DOCTOR')` NOT `hasRole('ROLE_DOCTOR')` (Spring adds prefix automatically)
- **Multi-role checks**: Use `hasAnyRole('NURSE', 'RECEPTIONIST')` for OR logic

---

_Last Updated: Phase 7.1 Implementation - Checkpoint 1_
