# 🚀 Rydzo Auth Service - Quick Start Guide

## What's Included

A production-ready Spring Boot authentication microservice with:

✅ **OTP Authentication** - Email and SMS-based OTP  
✅ **Aadhaar Integration** - One-time Aadhaar verification  
✅ **OAuth2 Social Login** - Google, GitHub, Microsoft  
✅ **JWT Tokens** - Secure access and refresh tokens  
✅ **Role-Based Access** - USER, DRIVER, VENDOR, ADMIN  
✅ **Comprehensive APIs** - RESTful endpoints  
✅ **Full Test Suite** - Unit and integration tests  
✅ **Docker Ready** - Dockerfile & docker-compose included  

## Project Structure

```
rydzo-auth-service/
├── src/main/java/com/rydzo/auth/
│   ├── config/              # Configuration classes
│   ├── controller/          # REST API endpoints
│   ├── service/             # Business logic
│   ├── repository/          # Data access layer
│   ├── entity/              # JPA entities
│   ├── dto/                 # Data transfer objects
│   ├── exception/           # Exception handling
│   ├── util/                # Utility classes
│   └── security/            # Security configurations
├── src/main/resources/
│   └── application.yml      # Application configuration
├── src/test/                # Unit tests
├── pom.xml                  # Maven dependencies
├── Dockerfile               # Docker build
├── docker-compose.yml       # Docker Compose
├── README.md                # Full documentation
└── OAUTH2_SETUP.md          # OAuth2 configuration guide
```

## Installation & Setup

### Prerequisites
- Java 21+
- Maven 3.8+
- PostgreSQL 12+ (or use Docker)
- Git

### Option 1: Local Development

```bash
# Clone repository
cd rydzo-auth-service

# Build the project
mvn clean package -DskipTests

# Run tests
mvn test

# Start the service (requires PostgreSQL)
java -jar target/rydzo-auth-service-0.0.1-SNAPSHOT.jar
```

### Option 2: Docker

```bash
# Build and run with Docker Compose
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f auth-service
```

## Configuration

### Edit `src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/rydzo_auth
    username: postgres
    password: postgres

app:
  jwt:
    secret: your-secure-secret-key-min-32-chars

# OAuth2 Configuration
GOOGLE_CLIENT_ID: your-google-client-id
GOOGLE_CLIENT_SECRET: your-google-client-secret
GITHUB_CLIENT_ID: your-github-client-id
GITHUB_CLIENT_SECRET: your-github-client-secret
```

## Quick API Tests

### 1. Health Check
```bash
curl http://localhost:8080/auth/health
```

### 2. Signup
```bash
curl -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "phone": "9876543210",
    "firstName": "John",
    "lastName": "Doe",
    "role": "USER"
  }'
```

### 3. Send OTP
```bash
curl -X POST http://localhost:8080/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{
    "contactInfo": "user@example.com",
    "type": "EMAIL"
  }'
```

### 4. Verify OTP
```bash
curl -X POST http://localhost:8080/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{
    "contactInfo": "user@example.com",
    "otp": "123456"
  }'
```

### 5. Login with OTP
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "otp": "123456",
    "useOtp": true
  }'
```

### 6. Refresh Token
```bash
curl -X POST http://localhost:8080/auth/refresh-token \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "your-refresh-token"
  }'
```

## OAuth2 Social Login

### Setup Steps:
1. See **OAUTH2_SETUP.md** for detailed instructions
2. Register with Google, GitHub, Microsoft
3. Get Client ID & Client Secret
4. Set environment variables
5. Test using Postman collection

### Quick Test:
```bash
# Google Login
http://localhost:8080/oauth2/authorization/google

# GitHub Login
http://localhost:8080/oauth2/authorization/github

# Microsoft Login
http://localhost:8080/oauth2/authorization/microsoft
```

## Using Postman

1. Import **Rydzo_Auth_API.postman_collection.json**
2. Set environment variables
3. Start testing endpoints

## Database Setup

### Automatic (with Hibernate)
- Tables are created automatically on startup
- Update `hibernate.ddl-auto` in application.yml as needed

### Manual Setup
```sql
-- Create database
CREATE DATABASE rydzo_auth;

-- Connect to database
\c rydzo_auth;

-- Tables created automatically by JPA
```

## Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AuthServiceTest

# Run with coverage
mvn test jacoco:report
```

## Building for Production

```bash
# Build optimized JAR
mvn clean package -DskipTests -P production

# Create Docker image
docker build -t rydzo-auth-service:latest .

# Push to registry
docker tag rydzo-auth-service:latest your-registry/rydzo-auth-service:latest
docker push your-registry/rydzo-auth-service:latest
```

## Deployment

### Local:
```bash
java -jar rydzo-auth-service-0.0.1-SNAPSHOT.jar
```

### Docker:
```bash
docker run -d \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/rydzo_auth \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e APP_JWT_SECRET=your-secret \
  -p 8080:8080 \
  rydzo-auth-service:latest
```

### Kubernetes:
See deployment folder for K8s manifests

## API Documentation

**Full API Documentation**: See [README.md](./README.md)

Key Endpoints:
- `POST /auth/signup` - Register new user
- `POST /auth/login` - Login (password or OTP)
- `POST /auth/refresh-token` - Refresh access token
- `POST /auth/send-otp` - Send OTP
- `POST /auth/verify-otp` - Verify OTP
- `POST /auth/aadhaar/initiate` - Start Aadhaar verification
- `POST /auth/aadhaar/verify` - Verify Aadhaar
- `GET /oauth/callback` - OAuth2 callback
- `GET /oauth/user-info` - Get OAuth user info

## Features Implemented

### ✅ Core Authentication
- [x] Email/Phone based signup
- [x] Password hashing (BCrypt)
- [x] OTP generation and verification
- [x] Login with password
- [x] Login with OTP
- [x] Token refresh mechanism

### ✅ OAuth2 Integration
- [x] Google OAuth2
- [x] GitHub OAuth2
- [x] Microsoft Azure AD
- [x] Auto user registration
- [x] Email verification status

### ✅ Aadhaar Integration
- [x] Aadhaar number validation
- [x] OTP-based verification
- [x] User profile linkage

### ✅ Security
- [x] JWT token generation
- [x] Role-based access control
- [x] CORS configuration
- [x] Input validation
- [x] Exception handling
- [x] Rate limiting (OTP attempts)

### ✅ Data Management
- [x] User entity with full profile
- [x] OTP tracking and expiration
- [x] Role-based user types
- [x] Timestamp tracking

### ✅ Testing
- [x] Unit tests (service layer)
- [x] Integration tests (API)
- [x] Mock objects and Mockito

## Environment Variables

```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/rydzo_auth
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres

# JWT
APP_JWT_SECRET=your-very-secure-secret-key-minimum-32-chars

# OAuth2 - Google
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret

# OAuth2 - GitHub
GITHUB_CLIENT_ID=your-github-client-id
GITHUB_CLIENT_SECRET=your-github-client-secret

# OAuth2 - Microsoft
MICROSOFT_CLIENT_ID=your-microsoft-client-id
MICROSOFT_CLIENT_SECRET=your-microsoft-client-secret

# Twilio (for SMS OTP)
TWILIO_ACCOUNT_SID=your-twilio-sid
TWILIO_AUTH_TOKEN=your-twilio-token
TWILIO_FROM_NUMBER=+1234567890

# Aadhaar API
AADHAAR_API_URL=https://api.aadhaar.com/
AADHAAR_API_KEY=your-aadhaar-api-key
```

## Troubleshooting

### Service won't start
- Check PostgreSQL is running
- Verify database connection string
- Check logs for errors

### OTP not sending
- Configure Twilio credentials
- Check email settings (if using email OTP)

### OAuth2 not working
- Verify redirect URIs match provider settings
- Check client ID and secrets
- Ensure HTTPS in production

### JWT token errors
- Verify secret key is same across restarts
- Check token expiration
- Validate token format

## Support & Documentation

- **Full Docs**: [README.md](./README.md)
- **OAuth2 Guide**: [OAUTH2_SETUP.md](./OAUTH2_SETUP.md)
- **API Collection**: [Rydzo_Auth_API.postman_collection.json](./Rydzo_Auth_API.postman_collection.json)

## Next Steps

1. ✅ Clone/Pull the repository
2. ✅ Configure environment variables
3. ✅ Set up PostgreSQL (or use Docker)
4. ✅ Run `mvn clean install`
5. ✅ Start the service
6. ✅ Test APIs with Postman
7. ✅ Integrate with frontend

## License

Part of the Rydzo platform - All rights reserved

---

**Ready to integrate?** Start with [OAUTH2_SETUP.md](./OAUTH2_SETUP.md) for social login configuration!
