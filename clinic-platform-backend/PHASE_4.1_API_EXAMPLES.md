# PHASE 4.1 API EXAMPLES - Medical Record Module

## Base URL

```
http://localhost:8080/api/v1/medical-records
```

## Authentication Headers

All requests require:

```
Authorization: Bearer <JWT_TOKEN>
X-Clinic-Id: <CLINIC_UUID>
X-User-Id: <USER_UUID>
```

---

## 1. Create Medical Record

**Endpoint:** `POST /api/v1/medical-records`

**Prerequisites:**

- Appointment must be in `COMPLETED` status
- One medical record per appointment

**Request:**

```json
{
  "patientId": "550e8400-e29b-41d4-a716-446655440001",
  "appointmentId": "550e8400-e29b-41d4-a716-446655440002",
  "chiefComplaint": "Severe headache for 3 days",
  "icd10Main": "R51",
  "icd10Sub": "R51.9",
  "diagnosis": "Tension-type headache",
  "treatmentPlan": "Rest, ibuprofen 400mg TID, follow-up in 7 days",
  "vitalSignsJson": {
    "bloodPressure": "120/80",
    "heartRate": 72,
    "temperature": 36.8,
    "weight": 65.5,
    "height": 170
  },
  "followUpDate": "2025-12-26"
}
```

**Response:** `201 Created`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440003",
  "clinicId": "550e8400-e29b-41d4-a716-446655440000",
  "patientId": "550e8400-e29b-41d4-a716-446655440001",
  "doctorId": "550e8400-e29b-41d4-a716-446655440099",
  "appointmentId": "550e8400-e29b-41d4-a716-446655440002",
  "chiefComplaint": "Severe headache for 3 days",
  "icd10Main": "R51",
  "icd10Sub": "R51.9",
  "diagnosis": "Tension-type headache",
  "treatmentPlan": "Rest, ibuprofen 400mg TID, follow-up in 7 days",
  "vitalSignsJson": {
    "bloodPressure": "120/80",
    "heartRate": 72,
    "temperature": 36.8,
    "weight": 65.5,
    "height": 170
  },
  "followUpDate": "2025-12-26",
  "isFinalized": false,
  "recordHash": null,
  "finalizedAt": null,
  "finalizedBy": null,
  "createdAt": "2025-12-19T10:00:00",
  "updatedAt": "2025-12-19T10:00:00"
}
```

**Error Cases:**

```json
// Appointment not COMPLETED
{
  "errorCode": "APPOINTMENT_NOT_COMPLETED",
  "message": "Appointment must be COMPLETED before creating medical record. Current status: PENDING"
}

// Medical record already exists
{
  "errorCode": "BUSINESS_ERROR",
  "message": "Medical record already exists for appointment: 550e8400-e29b-41d4-a716-446655440002"
}
```

---

## 2. Update Medical Record

**Endpoint:** `PUT /api/v1/medical-records/{id}`

**Rules:**

- Only works when `is_finalized = false`
- Once finalized, NO updates allowed

**Request:**

```json
{
  "diagnosis": "Tension-type headache with mild hypertension",
  "treatmentPlan": "Rest, ibuprofen 400mg TID, lisinopril 10mg OD, follow-up in 7 days",
  "vitalSignsJson": {
    "bloodPressure": "135/85",
    "heartRate": 75,
    "temperature": 36.8,
    "weight": 65.5,
    "height": 170,
    "oxygenSaturation": 98
  }
}
```

**Response:** `200 OK`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440003",
  "diagnosis": "Tension-type headache with mild hypertension",
  "treatmentPlan": "Rest, ibuprofen 400mg TID, lisinopril 10mg OD, follow-up in 7 days",
  "vitalSignsJson": {
    "bloodPressure": "135/85",
    "heartRate": 75,
    "temperature": 36.8,
    "weight": 65.5,
    "height": 170,
    "oxygenSaturation": 98
  },
  "isFinalized": false,
  "updatedAt": "2025-12-19T10:15:00"
}
```

**Error Cases:**

```json
// Record is finalized
{
  "errorCode": "MEDICAL_RECORD_FINALIZED",
  "message": "Cannot update finalized medical record: 550e8400-e29b-41d4-a716-446655440003"
}
```

---

## 3. Add Service to Medical Record

**Endpoint:** `POST /api/v1/medical-records/{id}/services`

**Rules:**

- Only works when record is NOT finalized

**Request:**

```json
{
  "serviceId": "550e8400-e29b-41d4-a716-446655440010",
  "performerId": "550e8400-e29b-41d4-a716-446655440099",
  "quantity": 1,
  "price": 50000.0,
  "notes": "General consultation - headache assessment"
}
```

**Response:** `201 Created`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440020",
  "medicalRecordId": "550e8400-e29b-41d4-a716-446655440003",
  "serviceId": "550e8400-e29b-41d4-a716-446655440010",
  "performerId": "550e8400-e29b-41d4-a716-446655440099",
  "quantity": 1,
  "price": 50000.0,
  "notes": "General consultation - headache assessment",
  "createdAt": "2025-12-19T10:20:00"
}
```

**Add Multiple Services:**

```bash
# Blood pressure check
POST /api/v1/medical-records/{id}/services
{
  "serviceId": "550e8400-e29b-41d4-a716-446655440011",
  "quantity": 1,
  "price": 20000.00,
  "notes": "Blood pressure measurement"
}

# Medication prescription
POST /api/v1/medical-records/{id}/services
{
  "serviceId": "550e8400-e29b-41d4-a716-446655440012",
  "quantity": 2,
  "price": 35000.00,
  "notes": "Ibuprofen 400mg (30 tablets) + Lisinopril 10mg (30 tablets)"
}
```

---

## 4. Add Attachment to Medical Record

**Endpoint:** `POST /api/v1/medical-records/{id}/attachments`

**File Types:** `IMAGE`, `PDF`, `DICOM`

**Request:**

```json
{
  "fileType": "IMAGE",
  "fileUrl": "https://storage.clinic.com/attachments/550e8400-e29b-41d4-a716-446655440003/xray-2025-12-19.jpg",
  "fileName": "chest-xray-frontal.jpg",
  "fileSize": 2048576,
  "description": "Chest X-ray - frontal view"
}
```

**Response:** `201 Created`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440030",
  "medicalRecordId": "550e8400-e29b-41d4-a716-446655440003",
  "fileType": "IMAGE",
  "fileUrl": "https://storage.clinic.com/attachments/550e8400-e29b-41d4-a716-446655440003/xray-2025-12-19.jpg",
  "fileName": "chest-xray-frontal.jpg",
  "fileSize": 2048576,
  "description": "Chest X-ray - frontal view",
  "createdAt": "2025-12-19T10:25:00"
}
```

**Add PDF Attachment:**

```json
{
  "fileType": "PDF",
  "fileUrl": "https://storage.clinic.com/attachments/550e8400-e29b-41d4-a716-446655440003/lab-results-2025-12-19.pdf",
  "fileName": "complete-blood-count.pdf",
  "fileSize": 512000,
  "description": "Lab results - Complete Blood Count"
}
```

---

## 5. Finalize Medical Record

**Endpoint:** `POST /api/v1/medical-records/{id}/finalize`

**Critical Action:**

- Generates SHA-256 hash of all critical fields
- Sets `is_finalized = true`
- Records `finalized_at` timestamp
- Records `finalized_by` user ID
- **NO UPDATES ALLOWED AFTER THIS**

**Request:** (No body required)

```bash
POST /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003/finalize
```

**Response:** `200 OK`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440003",
  "clinicId": "550e8400-e29b-41d4-a716-446655440000",
  "patientId": "550e8400-e29b-41d4-a716-446655440001",
  "doctorId": "550e8400-e29b-41d4-a716-446655440099",
  "appointmentId": "550e8400-e29b-41d4-a716-446655440002",
  "chiefComplaint": "Severe headache for 3 days",
  "icd10Main": "R51",
  "icd10Sub": "R51.9",
  "diagnosis": "Tension-type headache with mild hypertension",
  "treatmentPlan": "Rest, ibuprofen 400mg TID, lisinopril 10mg OD, follow-up in 7 days",
  "vitalSignsJson": {
    "bloodPressure": "135/85",
    "heartRate": 75,
    "temperature": 36.8,
    "weight": 65.5,
    "height": 170,
    "oxygenSaturation": 98
  },
  "followUpDate": "2025-12-26",
  "isFinalized": true,
  "recordHash": "a3f5c8d9e1b2f4a6c7d8e9f0a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8a9b0",
  "finalizedAt": "2025-12-19T10:30:00",
  "finalizedBy": "550e8400-e29b-41d4-a716-446655440099",
  "createdAt": "2025-12-19T10:00:00",
  "updatedAt": "2025-12-19T10:30:00"
}
```

**Error Cases:**

```json
// Already finalized
{
  "errorCode": "MEDICAL_RECORD_FINALIZED",
  "message": "Medical record is already finalized: 550e8400-e29b-41d4-a716-446655440003"
}

// Missing required fields
{
  "errorCode": "BUSINESS_ERROR",
  "message": "Medical record is not ready for finalization. Required fields missing: 550e8400-e29b-41d4-a716-446655440003"
}
```

---

## 6. Get Medical Record by ID

**Endpoint:** `GET /api/v1/medical-records/{id}`

**Hash Verification:**

- For finalized records, hash is **automatically verified**
- Throws exception if hash mismatch detected

**Request:**

```bash
GET /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003
```

**Response:** `200 OK`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440003",
  "clinicId": "550e8400-e29b-41d4-a716-446655440000",
  "patientId": "550e8400-e29b-41d4-a716-446655440001",
  "doctorId": "550e8400-e29b-41d4-a716-446655440099",
  "appointmentId": "550e8400-e29b-41d4-a716-446655440002",
  "chiefComplaint": "Severe headache for 3 days",
  "diagnosis": "Tension-type headache with mild hypertension",
  "treatmentPlan": "Rest, ibuprofen 400mg TID, lisinopril 10mg OD, follow-up in 7 days",
  "vitalSignsJson": {
    "bloodPressure": "135/85",
    "heartRate": 75,
    "temperature": 36.8,
    "weight": 65.5,
    "height": 170,
    "oxygenSaturation": 98
  },
  "followUpDate": "2025-12-26",
  "isFinalized": true,
  "recordHash": "a3f5c8d9e1b2f4a6c7d8e9f0a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8a9b0",
  "finalizedAt": "2025-12-19T10:30:00",
  "finalizedBy": "550e8400-e29b-41d4-a716-446655440099",
  "createdAt": "2025-12-19T10:00:00",
  "updatedAt": "2025-12-19T10:30:00"
}
```

**Error Cases:**

```json
// Hash mismatch (data tampering detected)
{
  "errorCode": "MEDICAL_RECORD_HASH_MISMATCH",
  "message": "Medical record hash verification failed. Data may have been tampered: 550e8400-e29b-41d4-a716-446655440003"
}
```

---

## 7. Get Medical Records by Patient

**Endpoint:** `GET /api/v1/medical-records/patient/{patientId}`

**Sorted:** By creation date descending (newest first)

**Request:**

```bash
GET /api/v1/medical-records/patient/550e8400-e29b-41d4-a716-446655440001
```

**Response:** `200 OK`

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440005",
    "appointmentId": "550e8400-e29b-41d4-a716-446655440004",
    "chiefComplaint": "Follow-up for headache",
    "diagnosis": "Resolved tension-type headache",
    "isFinalized": true,
    "recordHash": "b4g6d9e2c3f5a7b8d9e0f1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1",
    "finalizedAt": "2025-12-26T14:00:00",
    "createdAt": "2025-12-26T13:00:00"
  },
  {
    "id": "550e8400-e29b-41d4-a716-446655440003",
    "appointmentId": "550e8400-e29b-41d4-a716-446655440002",
    "chiefComplaint": "Severe headache for 3 days",
    "diagnosis": "Tension-type headache with mild hypertension",
    "isFinalized": true,
    "recordHash": "a3f5c8d9e1b2f4a6c7d8e9f0a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8a9b0",
    "finalizedAt": "2025-12-19T10:30:00",
    "createdAt": "2025-12-19T10:00:00"
  }
]
```

---

## 8. Get Services for Medical Record

**Endpoint:** `GET /api/v1/medical-records/{id}/services`

**Request:**

```bash
GET /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003/services
```

**Response:** `200 OK`

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440020",
    "medicalRecordId": "550e8400-e29b-41d4-a716-446655440003",
    "serviceId": "550e8400-e29b-41d4-a716-446655440010",
    "performerId": "550e8400-e29b-41d4-a716-446655440099",
    "quantity": 1,
    "price": 50000.0,
    "notes": "General consultation - headache assessment",
    "createdAt": "2025-12-19T10:20:00"
  },
  {
    "id": "550e8400-e29b-41d4-a716-446655440021",
    "medicalRecordId": "550e8400-e29b-41d4-a716-446655440003",
    "serviceId": "550e8400-e29b-41d4-a716-446655440011",
    "quantity": 1,
    "price": 20000.0,
    "notes": "Blood pressure measurement",
    "createdAt": "2025-12-19T10:21:00"
  },
  {
    "id": "550e8400-e29b-41d4-a716-446655440022",
    "medicalRecordId": "550e8400-e29b-41d4-a716-446655440003",
    "serviceId": "550e8400-e29b-41d4-a716-446655440012",
    "quantity": 2,
    "price": 35000.0,
    "notes": "Ibuprofen 400mg (30 tablets) + Lisinopril 10mg (30 tablets)",
    "createdAt": "2025-12-19T10:22:00"
  }
]
```

**Total Service Cost:** 105,000.00

---

## 9. Get Attachments for Medical Record

**Endpoint:** `GET /api/v1/medical-records/{id}/attachments`

**Request:**

```bash
GET /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003/attachments
```

**Response:** `200 OK`

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440030",
    "medicalRecordId": "550e8400-e29b-41d4-a716-446655440003",
    "fileType": "IMAGE",
    "fileUrl": "https://storage.clinic.com/attachments/550e8400-e29b-41d4-a716-446655440003/xray-2025-12-19.jpg",
    "fileName": "chest-xray-frontal.jpg",
    "fileSize": 2048576,
    "description": "Chest X-ray - frontal view",
    "createdAt": "2025-12-19T10:25:00"
  },
  {
    "id": "550e8400-e29b-41d4-a716-446655440031",
    "medicalRecordId": "550e8400-e29b-41d4-a716-446655440003",
    "fileType": "PDF",
    "fileUrl": "https://storage.clinic.com/attachments/550e8400-e29b-41d4-a716-446655440003/lab-results-2025-12-19.pdf",
    "fileName": "complete-blood-count.pdf",
    "fileSize": 512000,
    "description": "Lab results - Complete Blood Count",
    "createdAt": "2025-12-19T10:26:00"
  }
]
```

---

## 10. Delete Medical Record (Soft Delete)

**Endpoint:** `DELETE /api/v1/medical-records/{id}`

**Rules:**

- Only works when `is_finalized = false`
- Soft delete (sets `deleted_at`)
- Cannot delete finalized records

**Request:**

```bash
DELETE /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003
```

**Response:** `204 No Content`

**Error Cases:**

```json
// Record is finalized
{
  "errorCode": "MEDICAL_RECORD_FINALIZED",
  "message": "Cannot delete finalized medical record: 550e8400-e29b-41d4-a716-446655440003"
}
```

---

## Complete Workflow Example

```bash
# 1. Complete appointment
PUT /api/v1/appointments/550e8400-e29b-41d4-a716-446655440002/complete

# 2. Create medical record
POST /api/v1/medical-records
{
  "patientId": "550e8400-e29b-41d4-a716-446655440001",
  "appointmentId": "550e8400-e29b-41d4-a716-446655440002",
  "chiefComplaint": "Severe headache for 3 days",
  "vitalSignsJson": {
    "bloodPressure": "120/80",
    "heartRate": 72,
    "temperature": 36.8
  }
}
# → Record created with is_finalized = false

# 3. Update diagnosis
PUT /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003
{
  "diagnosis": "Tension-type headache with mild hypertension",
  "treatmentPlan": "Rest, ibuprofen 400mg TID, follow-up in 7 days"
}
# → Record updated successfully

# 4. Add services
POST /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003/services
{
  "serviceId": "550e8400-e29b-41d4-a716-446655440010",
  "quantity": 1,
  "price": 50000.00
}
# → Service added

# 5. Add attachments
POST /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003/attachments
{
  "fileType": "IMAGE",
  "fileUrl": "https://storage.clinic.com/xray.jpg",
  "fileName": "chest-xray.jpg"
}
# → Attachment added

# 6. Finalize record
POST /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003/finalize
# → Hash generated: a3f5c8d9e1b2f4a6...
# → is_finalized = true
# → NO MORE UPDATES ALLOWED

# 7. Attempt to update (WILL FAIL)
PUT /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003
# → ERROR: "Cannot update finalized medical record"

# 8. Read record (hash verified automatically)
GET /api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003
# → Hash verified ✅
# → Record returned
```

---

## Error Response Format

All errors follow this structure:

```json
{
  "errorCode": "ERROR_CODE",
  "message": "Human-readable error message",
  "timestamp": "2025-12-19T10:00:00",
  "path": "/api/v1/medical-records/550e8400-e29b-41d4-a716-446655440003"
}
```

**Common Error Codes:**

- `MEDICAL_RECORD_FINALIZED` - Record is finalized, cannot modify
- `MEDICAL_RECORD_HASH_MISMATCH` - Hash verification failed
- `APPOINTMENT_NOT_COMPLETED` - Appointment not completed
- `RESOURCE_NOT_FOUND` - Medical record not found
- `VALIDATION_ERROR` - Request validation failed

---

**API Version:** v1  
**Date:** 2025-12-19
