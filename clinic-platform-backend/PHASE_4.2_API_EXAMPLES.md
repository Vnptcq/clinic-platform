# PHASE 4.2 - API EXAMPLES

Complete API examples for Service Catalog and Medical Service operations with price snapshot pattern.

---

## 📋 TABLE OF CONTENTS

1. [Service Categories](#1-service-categories)
2. [Service Catalog Management](#2-service-catalog-management)
3. [Service Prices](#3-service-prices)
4. [Medical Services with Price Snapshot](#4-medical-services-with-price-snapshot)
5. [Error Handling](#5-error-handling)

---

## 1. SERVICE CATEGORIES

### 1.1 Create Service Category

**Request:**

```http
POST /api/v1/services/categories
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
Content-Type: application/json

{
  "code": "CONSULTATION",
  "name": "Consultation Services",
  "serviceType": "CONSULTATION"
}
```

**Response:** `201 Created`

```json
{
  "id": "987fcdeb-51a2-43f9-8765-123456789abc",
  "clinicId": "123e4567-e89b-12d3-a456-426614174000",
  "code": "CONSULTATION",
  "name": "Consultation Services",
  "serviceType": "CONSULTATION",
  "isActive": true,
  "createdAt": "2025-12-19T10:00:00",
  "updatedAt": "2025-12-19T10:00:00"
}
```

### 1.2 List All Categories

**Request:**

```http
GET /api/v1/services/categories
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
```

**Response:** `200 OK`

```json
[
  {
    "id": "987fcdeb-51a2-43f9-8765-123456789abc",
    "code": "CONSULTATION",
    "name": "Consultation Services",
    "serviceType": "CONSULTATION",
    "isActive": true
  },
  {
    "id": "456fcdeb-51a2-43f9-8765-987654321def",
    "code": "LAB",
    "name": "Laboratory Tests",
    "serviceType": "LAB",
    "isActive": true
  }
]
```

---

## 2. SERVICE CATALOG MANAGEMENT

### 2.1 Create Service with Prices

**Request:**

```http
POST /api/v1/services
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
Content-Type: application/json

{
  "categoryId": "987fcdeb-51a2-43f9-8765-123456789abc",
  "code": "CONS_GENERAL",
  "name": "General Consultation",
  "description": "Standard medical consultation with doctor",
  "unit": "lần",
  "isControlled": false,
  "requiresDoctor": true,
  "prices": [
    {
      "priceType": "BASE",
      "amount": 500000.00,
      "effectiveFrom": "2025-01-01",
      "effectiveTo": null
    },
    {
      "priceType": "INSURANCE",
      "amount": 400000.00,
      "effectiveFrom": "2025-01-01",
      "effectiveTo": null
    },
    {
      "priceType": "VIP",
      "amount": 800000.00,
      "effectiveFrom": "2025-01-01",
      "effectiveTo": null
    }
  ]
}
```

**Response:** `201 Created`

```json
{
  "id": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "clinicId": "123e4567-e89b-12d3-a456-426614174000",
  "categoryId": "987fcdeb-51a2-43f9-8765-123456789abc",
  "code": "CONS_GENERAL",
  "name": "General Consultation",
  "description": "Standard medical consultation with doctor",
  "unit": "lần",
  "isControlled": false,
  "requiresDoctor": true,
  "status": "ACTIVE",
  "prices": [
    {
      "id": "price-uuid-1",
      "priceType": "BASE",
      "amount": 500000.0,
      "effectiveFrom": "2025-01-01",
      "effectiveTo": null,
      "isCurrentlyEffective": true
    },
    {
      "id": "price-uuid-2",
      "priceType": "INSURANCE",
      "amount": 400000.0,
      "effectiveFrom": "2025-01-01",
      "effectiveTo": null,
      "isCurrentlyEffective": true
    },
    {
      "id": "price-uuid-3",
      "priceType": "VIP",
      "amount": 800000.0,
      "effectiveFrom": "2025-01-01",
      "effectiveTo": null,
      "isCurrentlyEffective": true
    }
  ],
  "createdAt": "2025-12-19T10:00:00",
  "updatedAt": "2025-12-19T10:00:00"
}
```

### 2.2 Update Service

**Request:**

```http
PUT /api/v1/services/111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
Content-Type: application/json

{
  "name": "General Consultation - Updated",
  "description": "Standard medical consultation with experienced doctor",
  "requiresDoctor": true
}
```

**Response:** `200 OK`

```json
{
  "id": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "name": "General Consultation - Updated",
  "description": "Standard medical consultation with experienced doctor",
  "requiresDoctor": true,
  "status": "ACTIVE",
  "updatedAt": "2025-12-19T11:00:00"
}
```

### 2.3 Deactivate Service

**Request:**

```http
POST /api/v1/services/111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa/deactivate
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
```

**Response:** `200 OK`

```json
{
  "id": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "status": "INACTIVE",
  "updatedAt": "2025-12-19T12:00:00"
}
```

### 2.4 Activate Service

**Request:**

```http
POST /api/v1/services/111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa/activate
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
```

**Response:** `200 OK`

```json
{
  "id": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "status": "ACTIVE",
  "updatedAt": "2025-12-19T13:00:00"
}
```

### 2.5 Get Service by ID

**Request:**

```http
GET /api/v1/services/111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
```

**Response:** `200 OK`

```json
{
  "id": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "clinicId": "123e4567-e89b-12d3-a456-426614174000",
  "categoryId": "987fcdeb-51a2-43f9-8765-123456789abc",
  "code": "CONS_GENERAL",
  "name": "General Consultation",
  "description": "Standard medical consultation with doctor",
  "unit": "lần",
  "isControlled": false,
  "requiresDoctor": true,
  "status": "ACTIVE",
  "prices": [
    {
      "priceType": "BASE",
      "amount": 500000.0,
      "effectiveFrom": "2025-01-01",
      "effectiveTo": null,
      "isCurrentlyEffective": true
    }
  ]
}
```

### 2.6 Get Services by Category

**Request:**

```http
GET /api/v1/services/category/987fcdeb-51a2-43f9-8765-123456789abc
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
```

**Response:** `200 OK`

```json
[
  {
    "id": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
    "code": "CONS_GENERAL",
    "name": "General Consultation",
    "status": "ACTIVE"
  },
  {
    "id": "222fcdeb-51a2-43f9-8765-bbbbbbbbbbbb",
    "code": "CONS_SPECIALIST",
    "name": "Specialist Consultation",
    "status": "ACTIVE"
  }
]
```

### 2.7 Get All Active Services

**Request:**

```http
GET /api/v1/services/active
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
```

**Response:** `200 OK`

```json
[
  {
    "id": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
    "code": "CONS_GENERAL",
    "name": "General Consultation",
    "categoryId": "987fcdeb-51a2-43f9-8765-123456789abc",
    "status": "ACTIVE"
  },
  {
    "id": "333fcdeb-51a2-43f9-8765-cccccccccccc",
    "code": "LAB_CBC",
    "name": "Complete Blood Count",
    "categoryId": "456fcdeb-51a2-43f9-8765-987654321def",
    "status": "ACTIVE"
  }
]
```

---

## 3. SERVICE PRICES

### 3.1 Price with Effective Date Range

**Scenario**: Price changes on 2025-02-01

**Create Service with Initial Price:**

```json
{
  "prices": [
    {
      "priceType": "BASE",
      "amount": 500000.0,
      "effectiveFrom": "2025-01-01",
      "effectiveTo": "2025-01-31"
    }
  ]
}
```

**Add New Price (via Update Service):**

```json
{
  "prices": [
    {
      "priceType": "BASE",
      "amount": 600000.0,
      "effectiveFrom": "2025-02-01",
      "effectiveTo": null
    }
  ]
}
```

**Result**: Service Response shows both prices

```json
{
  "prices": [
    {
      "priceType": "BASE",
      "amount": 500000.0,
      "effectiveFrom": "2025-01-01",
      "effectiveTo": "2025-01-31",
      "isCurrentlyEffective": false
    },
    {
      "priceType": "BASE",
      "amount": 600000.0,
      "effectiveFrom": "2025-02-01",
      "effectiveTo": null,
      "isCurrentlyEffective": true
    }
  ]
}
```

**Price Lookup Logic:**

- Request on 2025-01-15 → Returns 500,000 VND
- Request on 2025-02-15 → Returns 600,000 VND
- Medical services added on 2025-01-15 keep 500,000 VND forever (snapshot)

---

## 4. MEDICAL SERVICES WITH PRICE SNAPSHOT

### 4.1 Add Service to Medical Record (Price Snapshot)

**Request:**

```http
POST /api/v1/medical-records/record-uuid-123/services
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
Content-Type: application/json

{
  "serviceCatalogId": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "priceType": "BASE",
  "quantity": 1,
  "performerId": "doctor-uuid-456",
  "notes": "General health check"
}
```

**Internal Process:**

1. System validates:
   - Medical record exists and NOT finalized ✅
   - Service catalog ACTIVE ✅
   - Doctor permission (if controlled) ✅
2. System fetches effective price:
   - Query: `clinic_id` + `service_id` + `BASE` + `today`
   - Result: 500,000 VND
3. System creates MedicalService with **SNAPSHOT**:
   - `unit_price` = 500,000 (immutable)
   - `total_price` = 500,000 × 1 = 500,000

**Response:** `201 Created`

```json
{
  "id": "medical-service-uuid-789",
  "medicalRecordId": "record-uuid-123",
  "serviceCatalogId": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "serviceId": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "unitPrice": 500000.0,
  "quantity": 1,
  "totalPrice": 500000.0,
  "performerId": "doctor-uuid-456",
  "notes": "General health check",
  "createdAt": "2025-01-15T10:30:00"
}
```

**CRITICAL**: Even if the service price changes to 600,000 VND on 2025-02-01, this medical service retains 500,000 VND forever.

### 4.2 Add Multiple Units

**Request:**

```http
POST /api/v1/medical-records/record-uuid-123/services
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
Content-Type: application/json

{
  "serviceCatalogId": "333fcdeb-51a2-43f9-8765-cccccccccccc",
  "priceType": "INSURANCE",
  "quantity": 3,
  "performerId": "nurse-uuid-789",
  "notes": "Routine blood tests - 3 panels"
}
```

**Response:** `201 Created`

```json
{
  "id": "medical-service-uuid-abc",
  "serviceCatalogId": "333fcdeb-51a2-43f9-8765-cccccccccccc",
  "unitPrice": 200000.0,
  "quantity": 3,
  "totalPrice": 600000.0,
  "performerId": "nurse-uuid-789",
  "notes": "Routine blood tests - 3 panels",
  "createdAt": "2025-01-15T11:00:00"
}
```

**Calculation**: 200,000 VND × 3 = 600,000 VND (auto-calculated, immutable)

### 4.3 Add VIP Price Service

**Request:**

```http
POST /api/v1/medical-records/record-uuid-vip/services
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
Content-Type: application/json

{
  "serviceCatalogId": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "priceType": "VIP",
  "quantity": 1,
  "performerId": "doctor-uuid-456",
  "notes": "VIP patient - priority service"
}
```

**Response:** `201 Created`

```json
{
  "id": "medical-service-uuid-vip",
  "serviceCatalogId": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "unitPrice": 800000.0,
  "quantity": 1,
  "totalPrice": 800000.0,
  "notes": "VIP patient - priority service",
  "createdAt": "2025-01-15T12:00:00"
}
```

### 4.4 Get Services for Medical Record

**Request:**

```http
GET /api/v1/medical-records/record-uuid-123/services
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
```

**Response:** `200 OK`

```json
[
  {
    "id": "medical-service-uuid-789",
    "serviceCatalogId": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
    "unitPrice": 500000.0,
    "quantity": 1,
    "totalPrice": 500000.0,
    "notes": "General health check",
    "createdAt": "2025-01-15T10:30:00"
  },
  {
    "id": "medical-service-uuid-abc",
    "serviceCatalogId": "333fcdeb-51a2-43f9-8765-cccccccccccc",
    "unitPrice": 200000.0,
    "quantity": 3,
    "totalPrice": 600000.0,
    "notes": "Routine blood tests - 3 panels",
    "createdAt": "2025-01-15T11:00:00"
  }
]
```

**Total Record Cost**: 500,000 + 600,000 = 1,100,000 VND

### 4.5 Remove Service from Medical Record

**Request:**

```http
DELETE /api/v1/medical-records/services/medical-service-uuid-789
X-Clinic-Id: 123e4567-e89b-12d3-a456-426614174000
```

**Response:** `204 No Content`

**Note**: Only works if medical record is NOT finalized.

---

## 5. ERROR HANDLING

### 5.1 Service Not Active

**Request:**

```http
POST /api/v1/medical-records/record-uuid-123/services
Content-Type: application/json

{
  "serviceCatalogId": "inactive-service-uuid",
  "priceType": "BASE",
  "quantity": 1
}
```

**Response:** `400 Bad Request`

```json
{
  "error": "ServiceNotActiveException",
  "message": "Service is not active: CONS_GENERAL",
  "timestamp": "2025-12-19T10:00:00"
}
```

### 5.2 Price Not Found

**Request:**

```http
POST /api/v1/medical-records/record-uuid-123/services
Content-Type: application/json

{
  "serviceCatalogId": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "priceType": "INSURANCE",
  "quantity": 1
}
```

**Response:** `404 Not Found`

```json
{
  "error": "ServicePriceNotFoundException",
  "message": "No effective price found for service: CONS_GENERAL, priceType: INSURANCE, date: 2025-12-19",
  "timestamp": "2025-12-19T10:00:00"
}
```

### 5.3 Medical Record Finalized

**Request:**

```http
POST /api/v1/medical-records/finalized-record-uuid/services
Content-Type: application/json

{
  "serviceCatalogId": "111fcdeb-51a2-43f9-8765-aaaaaaaaaaaa",
  "priceType": "BASE",
  "quantity": 1
}
```

**Response:** `400 Bad Request`

```json
{
  "error": "IllegalStateException",
  "message": "Cannot add service to finalized medical record: finalized-record-uuid",
  "timestamp": "2025-12-19T10:00:00"
}
```

### 5.4 Unauthorized Controlled Service

**Request:**

```http
POST /api/v1/medical-records/record-uuid-123/services
Content-Type: application/json

{
  "serviceCatalogId": "controlled-medication-uuid",
  "priceType": "BASE",
  "quantity": 10,
  "performerId": "nurse-uuid-789"
}
```

**Response:** `403 Forbidden`

```json
{
  "error": "UnauthorizedServiceAccessException",
  "message": "Controlled service requires doctor authorization",
  "timestamp": "2025-12-19T10:00:00"
}
```

### 5.5 Price Date Overlap

**Request:**

```http
POST /api/v1/services
Content-Type: application/json

{
  "categoryId": "987fcdeb-51a2-43f9-8765-123456789abc",
  "code": "CONS_GENERAL",
  "prices": [
    {
      "priceType": "BASE",
      "amount": 500000.00,
      "effectiveFrom": "2025-01-01",
      "effectiveTo": "2025-06-30"
    },
    {
      "priceType": "BASE",
      "amount": 550000.00,
      "effectiveFrom": "2025-05-01",
      "effectiveTo": null
    }
  ]
}
```

**Response:** `400 Bad Request`

```json
{
  "error": "PriceDateOverlapException",
  "message": "Price dates overlap with existing price for service: CONS_GENERAL",
  "timestamp": "2025-12-19T10:00:00"
}
```

---

## 🔐 AUTHENTICATION & AUTHORIZATION

All endpoints require:

```http
X-Clinic-Id: {clinicId}
Authorization: Bearer {jwt_token}
```

**Role-based permissions:**

- **ADMIN**: All operations
- **DOCTOR**: Create/read services, add controlled services to records
- **NURSE**: Read services, add non-controlled services to records
- **RECEPTIONIST**: Read-only access

---

## 📊 BUSINESS SCENARIOS

### Scenario 1: Price Increase Mid-Year

**January 2025**: General Consultation = 500,000 VND  
**February 2025**: Price increased to 600,000 VND

**Patient A** (visited Jan 15):

- Medical service snapshot: 500,000 VND
- Invoice: 500,000 VND ✅

**Patient B** (visited Feb 15):

- Medical service snapshot: 600,000 VND
- Invoice: 600,000 VND ✅

**Result**: Fair billing - patients pay the price valid at their visit date.

### Scenario 2: Insurance vs. Base Price

**Service**: Lab Test CBC  
**Base Price**: 200,000 VND  
**Insurance Price**: 150,000 VND

**Patient with insurance**:

```json
{
  "priceType": "INSURANCE",
  "unitPrice": 150000.0
}
```

**Patient without insurance**:

```json
{
  "priceType": "BASE",
  "unitPrice": 200000.0
}
```

### Scenario 3: VIP Service Premium

**Service**: Specialist Consultation  
**Base**: 800,000 VND  
**VIP**: 1,500,000 VND

**VIP patient gets**:

- Premium pricing (1,500,000 VND)
- Snapshot at VIP rate
- Invoice reflects VIP service level

---

## ✅ BEST PRACTICES

1. **Always specify `priceType`** in requests (BASE, INSURANCE, VIP)
2. **Check service `status`** before adding to records
3. **Validate `quantity` ≥ 1**
4. **Use effective dates** to manage price changes gracefully
5. **Never modify `unit_price` or `total_price`** after creation
6. **Finalize medical records** only after all services are added
7. **Use category filtering** to improve service selection UX
8. **Monitor for INACTIVE services** in active medical records

---

**Documentation Version**: 1.0  
**Phase**: 4.2  
**Date**: December 19, 2025
