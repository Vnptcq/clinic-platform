# API Testing Examples

This document provides curl examples for testing the Clinic ERP API.

## Authentication Endpoints

### 1. Register New User

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "SecurePass123",
    "phone": "+84987654321"
  }'
```

**Expected Response:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": "uuid",
    "username": "john_doe",
    "email": "john@example.com",
    "phone": "+84987654321",
    "status": "ACTIVE",
    "roles": ["USER"],
    "permissions": []
  }
}
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "Admin@123"
  }'
```

**Expected Response:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": "uuid",
    "username": "admin",
    "email": "admin@clinic.com",
    "status": "ACTIVE",
    "roles": ["SUPER_ADMIN"],
    "permissions": ["user.view", "user.create", ...]
  }
}
```

### 3. Refresh Token

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_REFRESH_TOKEN"
  }'
```

## Testing with Swagger UI

1. **Start the application:**

   ```bash
   mvn spring-boot:run
   ```

2. **Open Swagger UI:**

   ```
   http://localhost:8080/swagger-ui.html
   ```

3. **Login to get token:**

   - Expand `Authentication` section
   - Try out `/api/v1/auth/login`
   - Use credentials: `admin` / `Admin@123`
   - Copy the `accessToken` from response

4. **Authorize Swagger:**

   - Click the **"Authorize"** button (lock icon) at the top
   - Enter: `Bearer <paste_your_access_token_here>`
   - Click **"Authorize"**
   - Click **"Close"**

5. **Test authenticated endpoints:**
   - Now all endpoints will include the Bearer token automatically
   - You can test any protected endpoint

## Error Responses

### 400 Bad Request - Validation Error

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid request parameters",
  "code": "VALIDATION_ERROR",
  "path": "/api/v1/auth/register",
  "details": {
    "username": "Username must be between 3 and 50 characters",
    "email": "Email must be valid"
  }
}
```

### 401 Unauthorized

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication failed",
  "code": "AUTHENTICATION_FAILED",
  "path": "/api/v1/users/me"
}
```

### 403 Forbidden

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "You are not authorized to perform this action",
  "code": "UNAUTHORIZED",
  "path": "/api/v1/users"
}
```

### 404 Not Found

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: 123",
  "code": "RESOURCE_NOT_FOUND",
  "path": "/api/v1/users/123"
}
```

## Testing Scenarios

### Scenario 1: New User Registration and Login

```bash
# 1. Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username": "testuser", "email": "test@test.com", "password": "Test@123"}'

# 2. Login (should work immediately)
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "testuser", "password": "Test@123"}'
```

### Scenario 2: Token Refresh

```bash
# 1. Login
RESPONSE=$(curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "Admin@123"}')

# 2. Extract refresh token (requires jq)
REFRESH_TOKEN=$(echo $RESPONSE | jq -r '.refreshToken')

# 3. Refresh access token
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\": \"$REFRESH_TOKEN\"}"
```

### Scenario 3: Failed Login (Account Lockout)

```bash
# Try wrong password 5 times
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/v1/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username": "admin", "password": "WrongPassword"}'
done

# 6th attempt should return account locked error
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "Admin@123"}'
```

**Expected Response:**

```json
{
  "status": 400,
  "error": "Business Error",
  "message": "User account is locked. Please try again later.",
  "code": "USER_LOCKED"
}
```

## Postman Collection

You can also import the OpenAPI spec into Postman:

1. Open Postman
2. Click **Import**
3. Select **Link**
4. Enter: `http://localhost:8080/v3/api-docs`
5. Click **Import**

This will create a complete collection of all API endpoints.

## Environment Variables for Testing

Create a `.env` file:

```properties
BASE_URL=http://localhost:8080
ADMIN_USERNAME=admin
ADMIN_PASSWORD=Admin@123
```

## Notes

- All timestamps are in ISO-8601 format
- All IDs are UUIDs
- Access tokens expire after 24 hours
- Refresh tokens expire after 7 days
- Failed login attempts are reset on successful login
- Account is locked for 24 hours after 5 failed attempts
