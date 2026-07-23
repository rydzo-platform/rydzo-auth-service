# Rydzo Auth Service

A comprehensive Spring Boot microservice for authentication and authorization with support for OTP-based login, Aadhaar verification, and OAuth2 integration.

## Features

- **OTP Authentication**: Email and SMS-based OTP for secure login and signup
- **Aadhaar Integration**: One-time Aadhaar verification for enhanced security
- **JWT Tokens**: Secure JWT-based access and refresh tokens
- **Role-Based Access Control**: USER, DRIVER, VENDOR, ADMIN roles
- **OAuth2 Support**: Social login integration ready
- **RESTful APIs**: Clean and intuitive REST endpoints

## Architecture

```
com.rydzo.auth
├── entity/           # JPA Entities (User, OtpVerification)
├── dto/              # Data Transfer Objects (requests/responses)
├── repository/       # Data access layer
├── service/          # Business logic layer
├── controller/       # REST API endpoints
├── security/         # Security configurations
├── exception/        # Exception handling
├── util/             # Utility classes (JWT, OTP generation)
└── config/           # Application configurations
```

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20) UNIQUE,
    password VARCHAR(255),
    aadhaar_number VARCHAR(12) UNIQUE,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    role VARCHAR(50),
    aadhaar_verified BOOLEAN,
    email_verified BOOLEAN,
    phone_verified BOOLEAN,
    enabled BOOLEAN DEFAULT true,
    created_at BIGINT NOT NULL,
    updated_at BIGINT
);

CREATE TABLE otp_verifications (
    id BIGSERIAL PRIMARY KEY,
    contact_info VARCHAR(255) NOT NULL,
    otp VARCHAR(10) NOT NULL,
    type VARCHAR(50),
    attempts INT DEFAULT 0,
    verified BOOLEAN DEFAULT false,
    created_at BIGINT NOT NULL,
    expires_at BIGINT NOT NULL
);
```

## API Endpoints

### Authentication Endpoints

#### 1. Signup
```http
POST /auth/signup
Content-Type: application/json

{
  "email": "user@example.com",
  "phone": "9876543210",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER"
}

Response:
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "user": {
    "id": 1,
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "USER",
    "aadhaarVerified": false,
    "emailVerified": false,
    "phoneVerified": false
  }
}
```

#### 2. Login with Password
```http
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "useOtp": false
}

Response:
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "user": { ... }
}
```

#### 3. Login with OTP
```http
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "otp": "123456",
  "useOtp": true
}
```

#### 4. Send OTP
```http
POST /auth/send-otp
Content-Type: application/json

{
  "contactInfo": "user@example.com",
  "type": "EMAIL"
}

Response:
{
  "message": "OTP sent successfully"
}
```

#### 5. Verify OTP
```http
POST /auth/verify-otp
Content-Type: application/json

{
  "contactInfo": "user@example.com",
  "otp": "123456"
}

Response:
{
  "verified": true,
  "message": "OTP verified successfully"
}
```

#### 6. Refresh Token
```http
POST /auth/refresh-token
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9..."
}

Response:
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "user": { ... }
}
```

#### 7. Health Check
```http
GET /auth/health

Response:
{
  "status": "UP",
  "service": "Rydzo Auth Service"
}
```

### Aadhaar Endpoints

#### 1. Initiate Aadhaar Verification
```http
POST /auth/aadhaar/initiate?aadhaarNumber=123456789012&userEmail=user@example.com

Response:
{
  "message": "Aadhaar verification initiated",
  "aadhaarNumber": "123456789012"
}
```

#### 2. Verify Aadhaar
```http
POST /auth/aadhaar/verify
Content-Type: application/json

{
  "aadhaarNumber": "123456789012",
  "otp": "123456",
  "userEmail": "user@example.com"
}

Response:
{
  "message": "Aadhaar verified successfully",
  "aadhaarNumber": "123456789012"
}
```

## User Roles

- **USER**: Regular user
- **DRIVER**: Driver role for ride-sharing
- **VENDOR**: Vendor/service provider
- **ADMIN**: System administrator

## Setup and Installation

### Prerequisites
- Java 21+
- Maven 3.8+
- PostgreSQL 12+

### Configuration

Update `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/rydzo_auth
    username: postgres
    password: postgres

app:
  jwt:
    secret: your-secret-key
    expiration: 86400000

aadhaar:
  api:
    url: https://api.aadhaar.com/
    key: your-aadhaar-key

twilio:
  account:
    sid: your-twilio-sid
  auth:
    token: your-twilio-token
  from:
    number: your-twilio-number
```

### Build
```bash
mvn clean package
```

### Run
```bash
java -jar target/rydzo-auth-service-0.0.1-SNAPSHOT.jar
```

Or using Maven:
```bash
mvn spring-boot:run
```

## Testing

Run unit tests:
```bash
mvn test
```

Run integration tests:
```bash
mvn test -Dgroups=integration
```

## API Authentication

All protected endpoints require the `Authorization` header:
```
Authorization: Bearer <access-token>
```

## Security Features

- Password encryption using BCrypt
- JWT token-based stateless authentication
- OTP rate limiting (max 5 attempts)
- OTP expiration (10 minutes)
- Role-based authorization
- CORS configuration
- Input validation

## Error Handling

```json
{
  "status": 400,
  "message": "Invalid OTP",
  "timestamp": 1719159600000
}
```

Status codes:
- 200: OK
- 201: Created
- 400: Bad Request
- 401: Unauthorized
- 404: Not Found
- 500: Internal Server Error

## Future Enhancements

- Two-factor authentication (2FA)
- Biometric authentication
- Social login (Google, GitHub, etc.)
- Multi-device session management
- API rate limiting
- Audit logging

## License

This project is part of the Rydzo platform.
