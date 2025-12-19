# Phase 3.1 - Patient & Medical Profile Module

## Implementation Summary

### Overview

Phase 3.1 implements the Patient and Medical Profile module with multi-tenant clinic scoping, medical record number generation, and user-patient relationships.

---

## Entities Implemented

### 1. Patient

**Location**: `modules/patient/entity/Patient.java`

**Key Features**:

- Multi-tenant with `clinic_id` foreign key
- Unique `medical_record_number` per clinic (format: `BN-<CLINIC_CODE>-000001`)
- Soft delete support via `deleted_at`
- Comprehensive medical profile fields
- Emergency contact information

**Fields**:

- Basic Info: `fullName`, `dob`, `gender`, `bloodType`
- Biometric: `height`, `weight`
- Contact: `phone`, `email`, `address`
- Medical: `chronicDiseases`, `allergiesText`
- Emergency: `emergencyContactName`, `emergencyContactPhone`
- Notes: `notes` (free text)

### 2. UserPatient (Junction Entity)

**Location**: `modules/patient/entity/UserPatient.java`

**Purpose**: Many-to-many relationship between User and Patient

**Key Features**:

- Links users to patients they can access
- Relation types: `SELF`, `PARENT`, `CHILD`, `SPOUSE`, `GUARDIAN`, `OTHER`
- Tracks when link was created (`linkedAt`)
- Unique constraint on `user_id + patient_id`

### 3. Insurance

**Location**: `modules/patient/entity/Insurance.java`

**Key Features**:

- Multiple insurance policies per patient
- Primary insurance flag (`isPrimary`)
- Validity checking via `expiryDate`
- Coverage details: percentage and max amount
- Soft delete support

**Fields**:

- Policy Info: `provider`, `policyNumber`, `expiryDate`
- Coverage: `coveragePercentage`, `maxCoverageAmount`
- Flags: `isPrimary`
- Notes: `notes` (free text)

---

## API Endpoints

### Patient APIs

#### POST /api/v1/patients

Create a new patient with auto-generated MRN

```json
{
  "clinicId": "uuid",
  "fullName": "Nguyen Van A",
  "dob": "1990-01-01",
  "gender": "MALE",
  "bloodType": "A+",
  "phone": "0901234567",
  "email": "patient@example.com"
}
```

#### GET /api/v1/patients/{id}?clinicId={uuid}

Get patient by ID within clinic scope

#### GET /api/v1/patients?keyword=abc&clinicId={uuid}

Search patients by keyword (name, MRN, phone)

#### PUT /api/v1/patients/{id}?clinicId={uuid}

Update patient information (partial updates supported)

#### DELETE /api/v1/patients/{id}?clinicId={uuid}

Soft delete a patient

#### POST /api/v1/patients/{id}/link-user

Link a user to a patient

```json
{
  "userId": "uuid",
  "relationType": "SELF"
}
```

#### GET /api/v1/patients/user/{userId}

Get all patients linked to a user

### Insurance APIs

#### POST /api/v1/insurances

Create a new insurance record

```json
{
  "patientId": "uuid",
  "provider": "Bảo Hiểm Xã Hội",
  "policyNumber": "INS-12345",
  "expiryDate": "2025-12-31",
  "coveragePercentage": 80,
  "isPrimary": true
}
```

#### GET /api/v1/insurances/{id}

Get insurance by ID

#### GET /api/v1/insurances/patient/{patientId}?validOnly=false

Get all insurances for a patient (filter by validity optional)

#### GET /api/v1/insurances/patient/{patientId}/primary

Get primary insurance for a patient

#### PUT /api/v1/insurances/{id}

Update insurance information

#### DELETE /api/v1/insurances/{id}

Soft delete an insurance record

---

## Business Logic Highlights

### Medical Record Number (MRN) Generation

**Location**: `PatientServiceImpl.generateMedicalRecordNumber()`

**Algorithm**:

1. Count existing patients in clinic
2. Increment counter
3. Format: `BN-<CLINIC_CODE>-{6-digit-number}`
4. Retry mechanism (3 attempts) for concurrent creation
5. Uniqueness validated at database level

**Example**: `BN-HN01-000001`, `BN-SG01-000042`

### Clinic Scoping

**All patient queries must include `clinic_id` for multi-tenancy**:

- Repository queries filter by `clinic_id AND deleted_at IS NULL`
- Service layer validates clinic exists before operations
- Controllers require `clinicId` parameter for patient operations

### User-Patient Linking

**Business Rules**:

1. User must exist
2. Patient must exist and not be deleted
3. Link must not already exist
4. Relation type is required and validated

**Use Cases**:

- Patient creates account → `SELF` relationship
- Parent manages child → `PARENT` relationship
- Guardian manages ward → `GUARDIAN` relationship

### Insurance Management

**Business Rules**:

1. Only one primary insurance per patient
2. Setting new primary automatically unsets previous primary
3. Policy number unique per patient
4. Validity calculated from `expiryDate`
5. Soft delete preserves history

---

## Database Schema

### Migrations Created

- **V11\_\_create_patients_table.sql**: Patients with clinic scoping
- **V12\_\_create_user_patients_table.sql**: User-patient relationships
- **V13\_\_create_insurances_table.sql**: Insurance policies

### Key Constraints

- `uk_patient_mrn_clinic`: Unique MRN per clinic
- `uk_user_patient`: Unique user-patient pairing
- `chk_coverage_percentage`: Coverage must be 0-100

### Indexes

- Patient: `clinic_id`, `medical_record_number`, `full_name`, `phone`, `deleted_at`
- UserPatient: `user_id`, `patient_id`
- Insurance: `patient_id`, `policy_number`, `deleted_at`

---

## Architecture

### Clean Architecture Pattern

```
Controller → Service → Repository → Database
```

**No business logic in controllers**:

- Controllers only handle HTTP concerns
- Validation happens at service layer
- DTOs for all request/response

### Dependency Structure

```
Patient (core entity)
├── UserPatient (relationship)
├── Insurance (related entity)
└── Clinic (tenant reference)
```

### Mappers (MapStruct)

- `PatientMapper`: Entity ↔ DTO conversion
- `UserPatientMapper`: Junction entity ↔ DTO
- `InsuranceMapper`: Entity ↔ DTO with validity calculation

---

## DTOs Summary

### Patient DTOs

- `CreatePatientRequest`: 17 fields with validation
- `UpdatePatientRequest`: Optional fields for partial updates
- `PatientResponse`: Full patient data with clinic info

### User-Patient DTOs

- `LinkUserPatientRequest`: UserId + relationType
- `UserPatientResponse`: Flattened relationship data

### Insurance DTOs

- `CreateInsuranceRequest`: Policy creation with validation
- `UpdateInsuranceRequest`: Optional fields for partial updates
- `InsuranceResponse`: Full insurance data with validity flag

---

## Validation Rules

### Patient Validation

- Full name: 2-200 characters, required
- Gender: `MALE`, `FEMALE`, `OTHER`
- Blood type: `A`, `B`, `AB`, `O` with optional Rh factor
- Height: 0-300 cm
- Weight: 0-500 kg
- Phone: Numeric with optional formatting
- Email: Valid email format
- DOB: Must be in the past

### Insurance Validation

- Provider: 2-200 characters, required
- Policy number: 2-100 characters, required
- Coverage: 0-100 percentage
- Expiry date: Must be in future (on creation)
- Max coverage: Positive decimal

---

## Testing Recommendations

### Unit Tests

1. MRN generation with concurrent scenarios
2. Clinic scoping validation
3. Soft delete filtering
4. Primary insurance toggling
5. User-patient link validation

### Integration Tests

1. Create patient → verify MRN format
2. Search patients by keyword
3. Link user to multiple patients
4. Update insurance → verify primary flag behavior
5. Soft delete patient → verify cascade effects

### API Tests

1. POST /api/v1/patients → 201 Created
2. GET with invalid clinicId → 404 Not Found
3. Link same user twice → 400 Bad Request
4. Delete patient → verify soft delete
5. Search with special characters

---

## Security Considerations

### Multi-Tenant Isolation

- All patient queries scoped by `clinic_id`
- Controllers enforce clinic parameter
- Repository queries include clinic filtering

### Soft Delete

- Never hard delete patients (preserve history)
- Deleted patients excluded from searches
- Insurances linked to deleted patients remain

### Data Privacy

- Sensitive medical data in TEXT fields
- Emergency contacts accessible
- User-patient links for access control

---

## Build Status

✅ **BUILD SUCCESS** (110 source files compiled)

**Warnings**:

- ClinicMapper unmapped audit fields (expected - handled by JPA)

**Files Created**: 23 files

- Entities: 3
- DTOs: 8
- Repositories: 3
- Services: 4
- Mappers: 3
- Controllers: 2
- Migrations: 3

---

## Next Steps (Future Phases)

### Phase 3.2 - Appointment & Scheduling

- Appointment entity
- Queue management
- Doctor availability checking
- Time slot management

### Phase 3.3 - Medical Records (EMR)

- MedicalRecord entity
- ICD-10 coding
- Treatment plans
- Medical attachments

### Phase 4 - Pharmacy & Inventory

- Medicine management
- Prescription handling
- Stock tracking

---

## Compilation

```bash
mvn clean compile -DskipTests
```

**Result**: ✅ BUILD SUCCESS

---

## Author Notes

**Design Decisions**:

1. **MRN generation in service layer** - More flexible than database sequences
2. **Soft delete everywhere** - Preserve medical history for compliance
3. **Clinic scoping at repository level** - Enforce multi-tenancy early
4. **UserPatient as separate entity** - Enable complex relationships
5. **Primary insurance flag** - Simplify billing logic

**Performance Considerations**:

- Indexed on search fields (name, phone, MRN)
- Lazy loading for relationships
- Soft delete index for fast filtering

**Compliance**:

- Medical record immutability (soft delete only)
- Audit trails via `AuditableEntity`
- Emergency contact always accessible
