# 🚀 Quick Start Guide

## Prerequisites

Ensure you have the following installed:

```bash
# Java 21
java -version
# Expected: openjdk version "21.x.x"

# Maven 3.9+
mvn -version

# PostgreSQL 16+
psql --version
```

## Step 1: Database Setup

```bash
# Option 1: Using createdb command
createdb clinic_erp

# Option 2: Using psql
psql -U postgres
CREATE DATABASE clinic_erp;
\q
```

## Step 2: Clone & Configure

```bash
# Navigate to project directory
cd /home/opit/Documents/clinic-platform/clinic-platform-backend

# Verify application.properties (optional)
cat src/main/resources/application.properties
```

**Important**: Update database credentials if needed in `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/clinic_erp
spring.datasource.username=postgres
spring.datasource.password=postgres
```

## Step 3: Build Project

```bash
# Clean and compile
mvn clean compile

# Expected output: BUILD SUCCESS
```

## Step 4: Run Application

```bash
# Run with Maven
mvn spring-boot:run

# Or build JAR and run
mvn clean package -DskipTests
java -jar target/clinic-platform-backend-0.0.1-SNAPSHOT.jar
```

**Expected output:**

```
Started ClinicPlatformBackendApplication in X seconds (process running on Virtual Threads)
```

## Step 5: Verify Application

### Check Health

```bash
curl http://localhost:8080/actuator/health
# Expected: {"status":"UP"}
```

### Access Swagger UI

Open browser: http://localhost:8080/swagger-ui.html

### Test Authentication

**1. Login as Admin:**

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
    "id": "...",
    "username": "admin",
    "email": "admin@clinic.com",
    "roles": ["SUPER_ADMIN"],
    "permissions": [...]
  }
}
```

**2. Register New User:**

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@123",
    "phone": "+84987654321"
  }'
```

**3. Refresh Token:**

```bash
# Use refreshToken from login response
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_REFRESH_TOKEN_HERE"
  }'
```

## Step 6: Test with Swagger UI

1. **Open Swagger UI**: http://localhost:8080/swagger-ui.html

2. **Login**:

   - Expand "Authentication" section
   - Try `/api/v1/auth/login`
   - Use: `admin` / `Admin@123`
   - Copy the `accessToken`

3. **Authorize**:

   - Click "Authorize" button (🔒 icon)
   - Enter: `Bearer YOUR_ACCESS_TOKEN`
   - Click "Authorize"

4. **Test Endpoints**:
   - Now all endpoints include your token automatically
   - Try creating users, testing protected routes

## Default Accounts

| Username | Password  | Role        | Description        |
| -------- | --------- | ----------- | ------------------ |
| admin    | Admin@123 | SUPER_ADMIN | Full system access |

⚠️ **Security**: Change default password after first login!

## Database Verification

```bash
# Connect to database
psql -U postgres -d clinic_erp

# Check tables
\dt

# Check roles
SELECT * FROM roles;

# Check permissions
SELECT * FROM permissions;

# Check admin user
SELECT id, username, email, status FROM users WHERE username = 'admin';

# Exit
\q
```

## Application URLs

| Service      | URL                                   |
| ------------ | ------------------------------------- |
| Application  | http://localhost:8080                 |
| Swagger UI   | http://localhost:8080/swagger-ui.html |
| API Docs     | http://localhost:8080/api-docs        |
| Actuator     | http://localhost:8080/actuator        |
| Health Check | http://localhost:8080/actuator/health |

## Configuration

### Change Port

Edit `application.properties`:

```properties
server.port=8081
```

### Change Database

Edit `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/your_database
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### JWT Secret

⚠️ **For production**, generate a new secret:

```bash
# Generate random 256-bit secret
openssl rand -hex 32
```

Update in `application.properties`:

```properties
app.jwt.secret=YOUR_NEW_SECRET_HERE
```

### Token Expiration

```properties
# Access token: 24 hours (in milliseconds)
app.jwt.expiration=86400000

# Refresh token: 7 days (in milliseconds)
app.jwt.refresh-expiration=604800000
```

## Troubleshooting

### Port Already in Use

```bash
# Find process using port 8080
lsof -i :8080

# Kill process
kill -9 <PID>

# Or change port in application.properties
```

### Database Connection Error

```
Caused by: PSQLException: Connection refused
```

**Solution:**

1. Check PostgreSQL is running: `sudo systemctl status postgresql`
2. Verify database exists: `psql -U postgres -l | grep clinic_erp`
3. Check credentials in `application.properties`

### Flyway Migration Error

```
Caused by: FlywayException: Found non-empty schema without schema history table
```

**Solution:**

```bash
# Drop and recreate database
dropdb clinic_erp
createdb clinic_erp

# Restart application
mvn spring-boot:run
```

### JWT Signature Error

```
Invalid JWT signature
```

**Solution:**

- Ensure `app.jwt.secret` is consistent
- Secret must be at least 256 bits (32 bytes)
- Do not change secret while tokens are active

## Development Commands

```bash
# Clean build
mvn clean install

# Run tests (when added)
mvn test

# Package without tests
mvn clean package -DskipTests

# Run with profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Debug mode
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

## Production Deployment

### Build JAR

```bash
mvn clean package -DskipTests
```

### Run in Production

```bash
java -jar target/clinic-platform-backend-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=prod \
  --spring.datasource.password=${DB_PASSWORD} \
  --app.jwt.secret=${JWT_SECRET}
```

### Environment Variables

```bash
export DB_HOST=your-db-host
export DB_PORT=5432
export DB_NAME=clinic_erp
export DB_USERNAME=postgres
export DB_PASSWORD=secure_password
export JWT_SECRET=your-256-bit-secret
```

### Docker (Optional)

Create `Dockerfile`:

```dockerfile
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:

```bash
docker build -t clinic-erp-backend .
docker run -p 8080:8080 clinic-erp-backend
```

## Next Steps

1. ✅ Verify all endpoints work
2. ✅ Change default admin password
3. ✅ Test authentication flow
4. ✅ Explore Swagger UI
5. 📝 Read [API_EXAMPLES.md](./API_EXAMPLES.md) for detailed examples
6. 📝 Read [README.md](./README.md) for full documentation
7. 🚀 Ready for Phase 2: Clinic & Organization Module

## Support

For issues or questions:

- Check [IMPLEMENTATION_SUMMARY.md](./IMPLEMENTATION_SUMMARY.md)
- Review [README.md](./README.md)
- Check troubleshooting section above

## Success Checklist

- [ ] PostgreSQL running
- [ ] Database created
- [ ] Application starts successfully
- [ ] Flyway migrations executed
- [ ] Admin login works
- [ ] User registration works
- [ ] Token refresh works
- [ ] Swagger UI accessible
- [ ] JWT authorization works

✅ All checked? You're ready to build amazing healthcare software! 🏥
