# PHASE 3.2 API EXAMPLES

## Appointment & Queue Module

---

## 🔑 AUTHENTICATION HEADER

All requests require clinic context:

```
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

---

## 📅 APPOINTMENT APIS

### 1. Create Appointment

**Request:**

```http
POST /api/appointments
Content-Type: application/json
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000

{
  "patientId": "123e4567-e89b-12d3-a456-426614174000",
  "doctorId": "223e4567-e89b-12d3-a456-426614174001",
  "roomId": "323e4567-e89b-12d3-a456-426614174002",
  "appointmentDate": "2025-12-20",
  "startTime": "09:00:00",
  "endTime": "09:30:00",
  "reason": "Regular checkup",
  "notes": "Patient reports mild headaches"
}
```

**Response (201 Created):**

```json
{
  "id": "423e4567-e89b-12d3-a456-426614174003",
  "clinicId": "550e8400-e29b-41d4-a716-446655440000",
  "patientId": "123e4567-e89b-12d3-a456-426614174000",
  "doctorId": "223e4567-e89b-12d3-a456-426614174001",
  "roomId": "323e4567-e89b-12d3-a456-426614174002",
  "appointmentDate": "2025-12-20",
  "startTime": "09:00:00",
  "endTime": "09:30:00",
  "status": "BOOKED",
  "reason": "Regular checkup",
  "notes": "Patient reports mild headaches",
  "checkedInAt": null,
  "startedAt": null,
  "completedAt": null,
  "cancelledAt": null,
  "cancellationReason": null,
  "createdAt": "2025-12-19T10:30:00",
  "updatedAt": "2025-12-19T10:30:00"
}
```

**Error (400 Bad Request - Time Conflict):**

```json
{
  "timestamp": "2025-12-19T10:30:00",
  "status": 400,
  "error": "Appointment Conflict",
  "message": "Doctor has overlapping appointment at the requested time",
  "path": "/api/appointments"
}
```

---

### 2. Get Appointment by ID

**Request:**

```http
GET /api/appointments/423e4567-e89b-12d3-a456-426614174003
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
{
  "id": "423e4567-e89b-12d3-a456-426614174003",
  "clinicId": "550e8400-e29b-41d4-a716-446655440000",
  "patientId": "123e4567-e89b-12d3-a456-426614174000",
  "doctorId": "223e4567-e89b-12d3-a456-426614174001",
  "roomId": "323e4567-e89b-12d3-a456-426614174002",
  "appointmentDate": "2025-12-20",
  "startTime": "09:00:00",
  "endTime": "09:30:00",
  "status": "BOOKED",
  "reason": "Regular checkup",
  "notes": "Patient reports mild headaches",
  "createdAt": "2025-12-19T10:30:00",
  "updatedAt": "2025-12-19T10:30:00"
}
```

---

### 3. List All Appointments (Paginated)

**Request:**

```http
GET /api/appointments?page=0&size=20&sort=appointmentDate,asc
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
{
  "content": [
    {
      "id": "423e4567-e89b-12d3-a456-426614174003",
      "clinicId": "550e8400-e29b-41d4-a716-446655440000",
      "patientId": "123e4567-e89b-12d3-a456-426614174000",
      "doctorId": "223e4567-e89b-12d3-a456-426614174001",
      "appointmentDate": "2025-12-20",
      "startTime": "09:00:00",
      "endTime": "09:30:00",
      "status": "BOOKED"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 1,
  "totalPages": 1
}
```

---

### 4. Get Appointments by Patient

**Request:**

```http
GET /api/appointments/patient/123e4567-e89b-12d3-a456-426614174000?page=0&size=10
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response:** Same paginated format as above

---

### 5. Get Appointments by Doctor

**Request:**

```http
GET /api/appointments/doctor/223e4567-e89b-12d3-a456-426614174001?page=0&size=10
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response:** Paginated list of doctor's appointments

---

### 6. Get Appointments by Date

**Request:**

```http
GET /api/appointments/date/2025-12-20
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
[
  {
    "id": "423e4567-e89b-12d3-a456-426614174003",
    "appointmentDate": "2025-12-20",
    "startTime": "09:00:00",
    "endTime": "09:30:00",
    "status": "BOOKED",
    "patientId": "123e4567-e89b-12d3-a456-426614174000",
    "doctorId": "223e4567-e89b-12d3-a456-426614174001"
  },
  {
    "id": "523e4567-e89b-12d3-a456-426614174004",
    "appointmentDate": "2025-12-20",
    "startTime": "10:00:00",
    "endTime": "10:30:00",
    "status": "BOOKED",
    "patientId": "223e4567-e89b-12d3-a456-426614174005",
    "doctorId": "223e4567-e89b-12d3-a456-426614174001"
  }
]
```

---

### 7. Update Appointment

**Request:**

```http
PUT /api/appointments/423e4567-e89b-12d3-a456-426614174003
Content-Type: application/json
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000

{
  "startTime": "10:00:00",
  "endTime": "10:30:00",
  "notes": "Rescheduled to 10:00 AM"
}
```

**Response (200 OK):** Updated appointment object

**Error (400 - Invalid Status):**

```json
{
  "message": "Can only update appointments with BOOKED status. Current status: CHECKED_IN"
}
```

---

### 8. Check-In Appointment

**Request:**

```http
POST /api/appointments/423e4567-e89b-12d3-a456-426614174003/check-in
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
{
  "id": "423e4567-e89b-12d3-a456-426614174003",
  "status": "CHECKED_IN",
  "checkedInAt": "2025-12-20T08:55:00",
  "appointmentDate": "2025-12-20",
  "startTime": "09:00:00",
  "endTime": "09:30:00"
}
```

**Side Effect:** Queue automatically created with sequential number

---

### 9. Start Appointment

**Request:**

```http
POST /api/appointments/423e4567-e89b-12d3-a456-426614174003/start
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
{
  "id": "423e4567-e89b-12d3-a456-426614174003",
  "status": "IN_PROGRESS",
  "checkedInAt": "2025-12-20T08:55:00",
  "startedAt": "2025-12-20T09:05:00"
}
```

---

### 10. Complete Appointment

**Request:**

```http
POST /api/appointments/423e4567-e89b-12d3-a456-426614174003/complete
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
{
  "id": "423e4567-e89b-12d3-a456-426614174003",
  "status": "COMPLETED",
  "checkedInAt": "2025-12-20T08:55:00",
  "startedAt": "2025-12-20T09:05:00",
  "completedAt": "2025-12-20T09:30:00"
}
```

---

### 11. Cancel Appointment

**Request:**

```http
POST /api/appointments/423e4567-e89b-12d3-a456-426614174003/cancel
Content-Type: application/json
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000

{
  "cancellationReason": "Patient requested cancellation due to emergency"
}
```

**Response (200 OK):**

```json
{
  "id": "423e4567-e89b-12d3-a456-426614174003",
  "status": "CANCELLED",
  "cancelledAt": "2025-12-20T08:45:00",
  "cancellationReason": "Patient requested cancellation due to emergency"
}
```

---

### 12. Delete Appointment (Soft Delete)

**Request:**

```http
DELETE /api/appointments/423e4567-e89b-12d3-a456-426614174003
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (204 No Content)**

---

## 🎫 QUEUE APIS

### 1. Get Queue by ID

**Request:**

```http
GET /api/queues/623e4567-e89b-12d3-a456-426614174006
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
{
  "id": "623e4567-e89b-12d3-a456-426614174006",
  "clinicId": "550e8400-e29b-41d4-a716-446655440000",
  "appointmentId": "423e4567-e89b-12d3-a456-426614174003",
  "queueDate": "2025-12-20",
  "queueNumber": 1,
  "formattedQueueNumber": "Q-001",
  "status": "WAITING",
  "calledAt": null,
  "servingStartedAt": null,
  "completedAt": null,
  "skippedAt": null,
  "notes": null,
  "createdAt": "2025-12-20T08:55:00",
  "updatedAt": "2025-12-20T08:55:00"
}
```

---

### 2. Get Queue by Appointment ID

**Request:**

```http
GET /api/queues/appointment/423e4567-e89b-12d3-a456-426614174003
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):** Same as above

---

### 3. Get All Queues for Date

**Request:**

```http
GET /api/queues/date/2025-12-20
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
[
  {
    "id": "623e4567-e89b-12d3-a456-426614174006",
    "queueNumber": 1,
    "formattedQueueNumber": "Q-001",
    "status": "WAITING",
    "queueDate": "2025-12-20"
  },
  {
    "id": "723e4567-e89b-12d3-a456-426614174007",
    "queueNumber": 2,
    "formattedQueueNumber": "Q-002",
    "status": "CALLED",
    "queueDate": "2025-12-20"
  },
  {
    "id": "823e4567-e89b-12d3-a456-426614174008",
    "queueNumber": 3,
    "formattedQueueNumber": "Q-003",
    "status": "SERVING",
    "queueDate": "2025-12-20"
  }
]
```

---

### 4. Get Waiting Queues for Date

**Request:**

```http
GET /api/queues/date/2025-12-20/waiting
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
[
  {
    "id": "623e4567-e89b-12d3-a456-426614174006",
    "queueNumber": 1,
    "formattedQueueNumber": "Q-001",
    "status": "WAITING",
    "queueDate": "2025-12-20"
  }
]
```

---

### 5. Call Queue

**Request:**

```http
POST /api/queues/623e4567-e89b-12d3-a456-426614174006/call
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
{
  "id": "623e4567-e89b-12d3-a456-426614174006",
  "status": "CALLED",
  "calledAt": "2025-12-20T09:00:00",
  "formattedQueueNumber": "Q-001"
}
```

---

### 6. Start Serving Queue

**Request:**

```http
POST /api/queues/623e4567-e89b-12d3-a456-426614174006/serve
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
{
  "id": "623e4567-e89b-12d3-a456-426614174006",
  "status": "SERVING",
  "calledAt": "2025-12-20T09:00:00",
  "servingStartedAt": "2025-12-20T09:05:00",
  "formattedQueueNumber": "Q-001"
}
```

**Side Effect:** Appointment status → IN_PROGRESS

---

### 7. Complete Queue

**Request:**

```http
POST /api/queues/623e4567-e89b-12d3-a456-426614174006/complete
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
{
  "id": "623e4567-e89b-12d3-a456-426614174006",
  "status": "COMPLETED",
  "calledAt": "2025-12-20T09:00:00",
  "servingStartedAt": "2025-12-20T09:05:00",
  "completedAt": "2025-12-20T09:30:00",
  "formattedQueueNumber": "Q-001"
}
```

**Side Effect:** Appointment status → COMPLETED

---

### 8. Skip Queue

**Request:**

```http
POST /api/queues/623e4567-e89b-12d3-a456-426614174006/skip
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**

```json
{
  "id": "623e4567-e89b-12d3-a456-426614174006",
  "status": "SKIPPED",
  "skippedAt": "2025-12-20T09:10:00",
  "formattedQueueNumber": "Q-001"
}
```

---

### 9. Update Queue Notes

**Request:**

```http
PATCH /api/queues/623e4567-e89b-12d3-a456-426614174006/notes
Content-Type: application/json
X-Clinic-Id: 550e8400-e29b-41d4-a716-446655440000

{
  "notes": "Patient requested to wait in main lobby"
}
```

**Response (200 OK):**

```json
{
  "id": "623e4567-e89b-12d3-a456-426614174006",
  "notes": "Patient requested to wait in main lobby",
  "formattedQueueNumber": "Q-001",
  "status": "WAITING"
}
```

---

## 🔄 COMPLETE WORKFLOW EXAMPLE

### Scenario: Patient Visit from Booking to Completion

#### Step 1: Create Appointment

```http
POST /api/appointments
{
  "patientId": "patient-uuid",
  "doctorId": "doctor-uuid",
  "roomId": "room-uuid",
  "appointmentDate": "2025-12-20",
  "startTime": "09:00:00",
  "endTime": "09:30:00",
  "reason": "Follow-up consultation"
}
→ Status: BOOKED
```

#### Step 2: Patient Arrives - Check In

```http
POST /api/appointments/{appointment-id}/check-in
→ Status: CHECKED_IN
→ Queue created automatically: Q-001
```

#### Step 3: Call Patient

```http
POST /api/queues/{queue-id}/call
→ Queue Status: CALLED
```

#### Step 4: Start Service

```http
POST /api/queues/{queue-id}/serve
→ Queue Status: SERVING
→ Appointment Status: IN_PROGRESS
```

#### Step 5: Complete Service

```http
POST /api/queues/{queue-id}/complete
→ Queue Status: COMPLETED
→ Appointment Status: COMPLETED
```

---

## ⚠️ ERROR RESPONSES

### Time Conflict

```json
{
  "status": 400,
  "error": "Appointment Conflict",
  "message": "Doctor has overlapping appointment at the requested time"
}
```

### Invalid Status Transition

```json
{
  "status": 400,
  "error": "Invalid Appointment Status",
  "message": "Can only check-in appointments with BOOKED status. Current status: COMPLETED"
}
```

### Resource Not Found

```json
{
  "status": 404,
  "error": "Resource Not Found",
  "message": "Appointment not found with ID: xyz in clinic: abc"
}
```

### Duplicate Queue

```json
{
  "status": 400,
  "error": "Queue Already Exists",
  "message": "Queue already exists for appointment: xyz"
}
```

---

## 📝 NOTES

- All timestamps in ISO 8601 format
- All UUIDs in standard format
- Queue numbers reset daily per clinic
- Deleted records excluded from queries
- Multi-tenant scoping enforced via header
