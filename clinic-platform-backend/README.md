# Clinic ERP Platform Backend

Multi-clinic ERP system for booking and managing healthcare services.

## Tech Stack

- **Java**: 21 (LTS)
- **Spring Boot**: 4.0.1
- **Database**: PostgreSQL
- **Migration**: Flyway
- **Security**: Spring Security + JWT (OAuth2 Resource Server)
- **Search**: Elasticsearch
- **API Documentation**: SpringDoc OpenAPI (Swagger)
- **Build Tool**: Maven

## Features

### Phase 1: Foundation (✅ Completed)

- ✅ Base entity with UUID primary key, soft delete, and auditing
- ✅ Global exception handler
- ✅ JWT authentication & authorization
- ✅ RBAC (Role-Based Access Control) with user permission override
- ✅ OpenAPI/Swagger documentation with JWT security
- ✅ Virtual threads enabled for high performance

### RBAC Model

The system implements a 3-level RBAC:

1. **Role Permissions**: Users inherit permissions from assigned roles
2. **User ALLOW Permissions**: Explicitly grant permissions (even if role doesn't have it)
3. **User DENY Permissions**: Explicitly deny permissions (even if role has it)

**Final Permission = Role Permissions + User ALLOW - User DENY**

### Permission Scopes

- `GLOBAL`: System-wide access (super admin)
- `CLINIC`: Clinic-level access
- `DEPARTMENT`: Department-level access
- `PERSONAL`: Personal data only

## Quick Start

### Prerequisites

- Java 21
- PostgreSQL 16+
- Maven 3.9+
- Docker (optional, for Elasticsearch)

### Database Setup

```bash
# Create database
createdb clinic_erp

# Or using psql
psql -U postgres
CREATE DATABASE clinic_erp;
```

### Run Application

```bash
# Build project
mvn clean install

# Run application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access Swagger UI

Open your browser and navigate to:

```
http://localhost:8080/swagger-ui.html
```

### Default Admin Account

```
Username: admin
Password: Admin@123
```

⚠️ **Change the default admin password after first login!**

## API Examples

### 1. User Registration

**POST** `/api/v1/auth/register`

```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123",
  "phone": "+84987654321"
}
```

**Response:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "username": "john_doe",
    "email": "john@example.com",
    "phone": "+84987654321",
    "status": "ACTIVE",
    "roles": ["USER"],
    "permissions": []
  }
}
```

### 2. User Login

**POST** `/api/v1/auth/login`

```json
{
  "username": "admin",
  "password": "Admin@123"
}
```

**Response:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "username": "admin",
    "email": "admin@clinic.com",
    "status": "ACTIVE",
    "roles": ["SUPER_ADMIN"],
    "permissions": [
      "user.view",
      "user.create",
      "user.update",
      "user.delete",
      "role.view",
      "role.create"
    ]
  }
}
```

### 3. Refresh Token

**POST** `/api/v1/auth/refresh`

```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "username": "admin",
    "email": "admin@clinic.com"
  }
}
```

### 4. Authenticated Request Example

All protected endpoints require Bearer token in Authorization header:

```bash
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### Using Swagger UI for Authentication

1. Click **"Authorize"** button (lock icon) in Swagger UI
2. Enter: `Bearer <your_access_token>`
3. Click **"Authorize"**
4. Now you can test all authenticated endpoints

## Database Schema

### Users Table

| Column             | Type      | Description                 |
| ------------------ | --------- | --------------------------- |
| id                 | UUID      | Primary key                 |
| username           | VARCHAR   | Unique username             |
| password_hash      | VARCHAR   | BCrypt hashed password      |
| email              | VARCHAR   | Unique email                |
| phone              | VARCHAR   | Phone number                |
| status             | VARCHAR   | ACTIVE, INACTIVE, SUSPENDED |
| failed_login_count | INTEGER   | Failed login attempts       |
| locked_until       | TIMESTAMP | Account lock expiration     |
| last_login_at      | TIMESTAMP | Last successful login       |
| created_at         | TIMESTAMP | Creation timestamp          |
| updated_at         | TIMESTAMP | Last update timestamp       |
| deleted_at         | TIMESTAMP | Soft delete timestamp       |

### Roles Table

| Column      | Type    | Description      |
| ----------- | ------- | ---------------- |
| id          | UUID    | Primary key      |
| name        | VARCHAR | Unique role name |
| description | VARCHAR | Role description |

### Permissions Table

| Column      | Type    | Description                          |
| ----------- | ------- | ------------------------------------ |
| id          | UUID    | Primary key                          |
| code        | VARCHAR | Unique permission code               |
| description | VARCHAR | Permission description               |
| module      | VARCHAR | Module name (user, role, patient)    |
| scope       | VARCHAR | GLOBAL, CLINIC, DEPARTMENT, PERSONAL |

### User Permissions (Override)

| Column        | Type      | Description                      |
| ------------- | --------- | -------------------------------- |
| user_id       | UUID      | Foreign key to users             |
| permission_id | UUID      | Foreign key to permissions       |
| action        | VARCHAR   | ALLOW or DENY                    |
| granted_at    | TIMESTAMP | Grant timestamp                  |
| expires_at    | TIMESTAMP | Permission expiration (optional) |

## Default Roles

| Role         | Description          |
| ------------ | -------------------- |
| SUPER_ADMIN  | Full system access   |
| ADMIN        | Clinic administrator |
| DOCTOR       | Medical doctor       |
| NURSE        | Nurse                |
| RECEPTIONIST | Receptionist         |
| USER         | Regular user/patient |

## Configuration

### Application Properties

Key configurations in `application.properties`:

```properties
# Virtual Threads (Java 21)
spring.threads.virtual.enabled=true

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/clinic_erp
spring.datasource.username=postgres
spring.datasource.password=postgres

# JWT
app.jwt.secret=your-secret-key-here
app.jwt.expiration=86400000        # 24 hours
app.jwt.refresh-expiration=604800000 # 7 days

# Flyway
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
```

## Security Features

- ✅ JWT-based stateless authentication
- ✅ BCrypt password hashing
- ✅ Account lockout after 5 failed login attempts (24 hours)
- ✅ RBAC with permission override
- ✅ Permission scope (GLOBAL, CLINIC, DEPARTMENT, PERSONAL)
- ✅ Token refresh mechanism
- ✅ CORS configuration
- ✅ Audit logging (created_by, updated_by)

## Next Steps

### Phase 2: Clinic & Organization (TODO)

- [ ] Clinic entity
- [ ] Department entity
- [ ] Room entity
- [ ] Staff entity (extends User)
- [ ] Doctor entity (specialization of Staff)
- [ ] Nurse entity (specialization of Staff)

### Phase 3: Patient Management (TODO)

- [ ] Patient entity
- [ ] Patient search with Elasticsearch
- [ ] Insurance information
- [ ] Medical history

### Phase 4: Appointment System (TODO)

- [ ] Appointment booking
- [ ] Queue management
- [ ] Doctor schedule
- [ ] Room allocation

### Phase 5: Medical Records (EMR) (TODO)

- [ ] Medical record
- [ ] Diagnosis (ICD-10)
- [ ] Prescription
- [ ] Lab orders & results
- [ ] Medical attachments (PDF, images, DICOM)

### Phase 6: Billing (TODO)

- [ ] Service catalog
- [ ] Price list
- [ ] Invoice generation
- [ ] Payment processing

## Development Guidelines

### Code Style

- Use Java Records for DTOs
- Use Lombok for entities (@Getter, @Setter, @Builder)
- Use MapStruct for object mapping
- Follow clean architecture: Controller → Service → Repository
- No business logic in controllers
- Use UUID for primary keys
- Implement soft delete (deleted_at)

### Database

- PostgreSQL is the source of truth
- Elasticsearch for search only
- Use Flyway for all schema changes
- No auto-DDL in production

### Security

- All endpoints except auth require JWT
- Use @PreAuthorize for method-level security
- Validate all input with Jakarta Validation
- Never log sensitive data (passwords, tokens)

## Troubleshooting

### Database Connection Error

```
Caused by: org.postgresql.util.PSQLException: Connection refused
```

**Solution:** Make sure PostgreSQL is running and credentials are correct.

### JWT Signature Error

```
Invalid JWT signature
```

**Solution:** Check `app.jwt.secret` in application.properties. Make sure it's consistent and at least 256 bits.

### Port Already in Use

```
Port 8080 was already in use
```

**Solution:** Change port in application.properties or kill the process using port 8080.

## License

MIT License

## Support

For questions or issues, contact: support@clinic.com
