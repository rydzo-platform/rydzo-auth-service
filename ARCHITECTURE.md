# Rydzo Auth Service - Architecture & API Flow

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     CLIENT APPLICATIONS                         │
│              (Web, Mobile, Third-party Services)                │
└────────────────────────────┬────────────────────────────────────┘
                             │
                    ┌────────▼────────┐
                    │  API Gateway    │
                    │  (CORS Enabled) │
                    └────────┬────────┘
                             │
     ┌───────────────────────┼───────────────────────┐
     │                       │                       │
     ▼                       ▼                       ▼
┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
│   Auth Controller │  │  OAuth2 Endpoint │  │ Aadhaar Endpoint │
│                  │  │                  │  │                  │
│ - /auth/signup   │  │ /oauth/callback  │  │ /aadhaar/verify  │
│ - /auth/login    │  │ /oauth/user-info │  │                  │
│ - /auth/refresh  │  │                  │  │                  │
│ - /auth/*        │  │                  │  │                  │
└────────┬─────────┘  └────────┬─────────┘  └────────┬─────────┘
         │                     │                     │
         └─────────────────────┼─────────────────────┘
                               │
                    ┌──────────▼──────────┐
                    │   Service Layer     │
                    │                     │
                    │ - AuthService       │
                    │ - OtpService        │
                    │ - OAuth2UserService │
                    │ - AadhaarService    │
                    └──────────┬──────────┘
                               │
         ┌─────────────────────┼─────────────────────┐
         │                     │                     │
         ▼                     ▼                     ▼
    ┌─────────────┐    ┌──────────────┐    ┌──────────────┐
    │ UserRepository   │ OtpRepository │    │ JWT Provider │
    │                 │                │    │              │
    └─────────┬───────┘                │    │ - Generate   │
              │                        │    │ - Validate   │
              └────────────┬───────────┘    │ - Extract    │
                           │                └──────────────┘
                           │
                    ┌──────▼──────┐
                    │  PostgreSQL  │
                    │  Database    │
                    │              │
                    │ - users      │
                    │ - otp_verif. │
                    └──────────────┘

         External Integrations
         ──────────────────────
    ┌─────────────┐  ┌────────────┐  ┌────────────┐
    │   Twilio    │  │   Google   │  │   GitHub   │
    │   (SMS)     │  │  (OAuth2)  │  │  (OAuth2)  │
    └─────────────┘  └────────────┘  └────────────┘
             ▲              ▲              ▲
             │              │              │
             └──────────────┼──────────────┘
                            │
                   OAuth2 Providers
```

---

## 🔄 Authentication Flows

### 1️⃣ Password-Based Login Flow

```
┌─────────┐
│ CLIENT  │
└────┬────┘
     │ POST /auth/login
     │ {email, password}
     ▼
┌─────────────────────┐
│  AuthController     │
│  .login()           │
└────────┬────────────┘
         │
         ▼
┌─────────────────────┐
│  AuthService        │
│  .login()           │
│                     │
│ 1. Find user by email
│ 2. Verify password
│ 3. Check if enabled
└────────┬────────────┘
         │
         ▼
┌─────────────────────┐
│  JwtTokenProvider   │
│  .generateToken()   │
│  .generateRefresh() │
└────────┬────────────┘
         │
         ▼
┌─────────────────────┐
│ AuthResponse (JWT)  │
│ - accessToken       │
│ - refreshToken      │
│ - user info         │
└─────────────────────┘
```

### 2️⃣ OTP-Based Login Flow

```
┌──────────┐
│ CLIENT   │
└────┬─────┘
     │ POST /auth/send-otp
     │ {contactInfo, type}
     ▼
┌──────────────────────┐
│ AuthController       │
│ .sendOtp()           │
└────────┬─────────────┘
         │
         ▼
┌──────────────────────┐
│ OtpService           │
│ .sendOtp()           │
│                      │
│ 1. Generate OTP
│ 2. Save to DB
│ 3. Send via Email/SMS
└────────┬─────────────┘
         │
         ├──────────────────────────┐
         │                          │
         ▼                          ▼
    ┌────────────┐          ┌──────────────┐
    │ Email      │          │ Twilio SMS   │
    │ Service    │          │ Service      │
    └────────────┘          └──────────────┘
         │                          │
         └──────────────────────────┘
                    │
                    ▼
         User receives OTP
                    │
                    │ POST /auth/login
                    │ {email, otp, useOtp: true}
                    ▼
         ┌──────────────────────┐
         │ AuthController       │
         │ .login()             │
         └────────┬─────────────┘
                  │
                  ▼
         ┌──────────────────────┐
         │ OtpService           │
         │ .verifyOtp()         │
         │                      │
         │ 1. Find OTP record   │
         │ 2. Check not expired │
         │ 3. Mark verified     │
         └────────┬─────────────┘
                  │
                  ▼
         ┌──────────────────────┐
         │ Generate JWT Token   │
         └────────┬─────────────┘
                  │
                  ▼
         ┌──────────────────────┐
         │ AuthResponse (JWT)   │
         └──────────────────────┘
```

### 3️⃣ OAuth2 Login Flow (Google/GitHub/Microsoft)

```
┌──────────┐
│ CLIENT   │ Click "Login with Google"
└────┬─────┘
     │
     ▼
┌────────────────────────────────┐
│ /oauth2/authorization/google   │
│ (Spring Security)              │
└────────┬───────────────────────┘
         │
         ▼
    ┌─────────────────┐
    │ Google OAuth    │
    │ Login Page      │
    └────────┬────────┘
             │
    User enters credentials
             │
             ▼
    ┌─────────────────┐
    │ Google redirects│
    │ with auth code  │
    └────────┬────────┘
             │
             ▼
┌─────────────────────────────────┐
│ /login/oauth2/code/google       │
│ (Spring Security)               │
│                                 │
│ 1. Exchange code for token
│ 2. Get user info from Google
│ 3. Call OAuth2UserService
└────────┬────────────────────────┘
         │
         ▼
┌──────────────────────────┐
│ OAuth2UserService        │
│ .loadUser()              │
│                          │
│ 1. Check if user exists  │
│ 2. Create if new         │
│ 3. Mark email verified   │
└────────┬─────────────────┘
         │
         ▼
┌──────────────────────────┐
│ OAuth2Controller         │
│ .handleCallback()        │
│                          │
│ 1. Extract OAuth info    │
│ 2. Generate JWT tokens   │
└────────┬─────────────────┘
         │
         ▼
┌──────────────────────────┐
│ AuthResponse + Provider  │
│ - accessToken            │
│ - refreshToken           │
│ - user info              │
│ - provider: "google"     │
└──────────────────────────┘
```

### 4️⃣ Aadhaar Verification Flow

```
┌──────────────────┐
│ CLIENT           │ POST /auth/aadhaar/initiate
└────┬─────────────┘ {aadhaarNumber, userEmail}
     │
     ▼
┌──────────────────────────┐
│ AadhaarController        │
│ .initiateVerification()  │
└────────┬─────────────────┘
         │
         ▼
┌──────────────────────────┐
│ AadhaarService           │
│ .initiateVerification()  │
│                          │
│ 1. Validate format       │
│ 2. Call Aadhaar API      │
└────────┬─────────────────┘
         │
         ▼
    ┌──────────────────┐
    │ Aadhaar API      │
    │ Sends OTP        │
    └────────┬─────────┘
             │
    User receives OTP
             │
             │ POST /auth/aadhaar/verify
             │ {aadhaarNumber, otp, userEmail}
             ▼
    ┌──────────────────────────────┐
    │ AadhaarController            │
    │ .verifyAadhaar()             │
    └────────┬─────────────────────┘
             │
             ▼
    ┌──────────────────────────────┐
    │ AadhaarService               │
    │ .verifyAadhaar()             │
    │                              │
    │ 1. Verify OTP with Aadhaar   │
    │ 2. Update user profile       │
    │ 3. Set aadhaarVerified=true  │
    └────────┬─────────────────────┘
             │
             ▼
    ┌──────────────────────┐
    │ Verification Success │
    └──────────────────────┘
```

---

## 📡 API Endpoint Grouping

```
┌──────────────────────────────────────────────┐
│          REST API STRUCTURE                  │
├──────────────────────────────────────────────┤
│                                              │
│ PUBLIC ENDPOINTS (No Auth Required)          │
│ ├─ POST /auth/signup                        │
│ ├─ POST /auth/login                         │
│ ├─ POST /auth/send-otp                      │
│ ├─ POST /auth/verify-otp                    │
│ ├─ POST /auth/refresh-token                 │
│ ├─ GET  /auth/health                        │
│ ├─ GET  /oauth2/authorization/google        │
│ ├─ GET  /oauth2/authorization/github        │
│ ├─ GET  /oauth2/authorization/microsoft     │
│ ├─ GET  /oauth/callback                     │
│ ├─ POST /auth/aadhaar/initiate              │
│ └─ POST /auth/aadhaar/verify                │
│                                              │
│ PROTECTED ENDPOINTS (JWT Auth Required)     │
│ ├─ GET  /oauth/user-info      [BEARER]     │
│ └─ Additional endpoints ready                │
│                                              │
└──────────────────────────────────────────────┘
```

---

## 🔐 Security Layers

```
┌────────────────────────────────────────────┐
│         SECURITY ARCHITECTURE              │
├────────────────────────────────────────────┤
│                                            │
│ Layer 1: Transport Security                │
│ ├─ HTTPS in production                     │
│ ├─ TLS 1.2+                                │
│ └─ Secure cookies (HttpOnly, SameSite)    │
│                                            │
│ Layer 2: Application Security              │
│ ├─ CSRF protection                         │
│ ├─ CORS validation                         │
│ ├─ Input validation                        │
│ └─ Rate limiting (OTP attempts)            │
│                                            │
│ Layer 3: Authentication                    │
│ ├─ Password: BCrypt hashing                │
│ ├─ OTP: 6-digit, 10-min expiry            │
│ ├─ JWT: HS512 signing, 24h + 7d tokens    │
│ └─ OAuth2: Secure code flow                │
│                                            │
│ Layer 4: Authorization                     │
│ ├─ Role-based access (4 roles)             │
│ ├─ Token validation                        │
│ └─ Endpoint protection                     │
│                                            │
│ Layer 5: Data Security                     │
│ ├─ Password encryption                     │
│ ├─ PII handling                            │
│ └─ Audit logging (ready)                   │
│                                            │
└────────────────────────────────────────────┘
```

---

## 🗂️ Data Model

```
USER ENTITY
├─ id (Primary Key)
├─ email (Unique)
├─ phone (Unique)
├─ password (Hashed)
├─ firstName
├─ lastName
├─ role (ENUM: USER, DRIVER, VENDOR, ADMIN)
├─ aadhaarNumber (Unique)
├─ aadhaarVerified (Boolean)
├─ emailVerified (Boolean)
├─ phoneVerified (Boolean)
├─ enabled (Boolean)
├─ createdAt (Timestamp)
└─ updatedAt (Timestamp)

OTP_VERIFICATION ENTITY
├─ id (Primary Key)
├─ contactInfo (Email/Phone)
├─ otp (6-digit code)
├─ type (ENUM: EMAIL, SMS)
├─ attempts (Count)
├─ verified (Boolean)
├─ createdAt (Timestamp)
└─ expiresAt (Timestamp)
```

---

## 📊 Request/Response Flow

```
HTTP Request
    │
    ▼
┌─────────────────────────────────┐
│ Controller (REST Endpoint)       │
│ - Receives HTTP request         │
│ - Validates path/method         │
└────────────┬────────────────────┘
             │
             ▼
┌─────────────────────────────────┐
│ DTO (Request) Deserialization   │
│ - JSON → Object                 │
│ - Validation (@Valid)           │
└────────────┬────────────────────┘
             │
             ▼
┌─────────────────────────────────┐
│ Service Layer                    │
│ - Business Logic                │
│ - Error Handling                │
└────────────┬────────────────────┘
             │
             ▼
┌─────────────────────────────────┐
│ Repository Layer                │
│ - Database Operations           │
│ - JPA Queries                   │
└────────────┬────────────────────┘
             │
             ▼
┌─────────────────────────────────┐
│ Exception Handler (if error)    │
│ - GlobalExceptionHandler        │
│ - Error response formatting     │
└────────────┬────────────────────┘
             │
             ▼
┌─────────────────────────────────┐
│ DTO (Response) Serialization    │
│ - Object → JSON                 │
└────────────┬────────────────────┘
             │
             ▼
┌─────────────────────────────────┐
│ HTTP Response                    │
│ - Status Code (200, 201, 401...) │
│ - Headers                       │
│ - JSON Body                     │
└─────────────────────────────────┘
```

---

## 🚀 Deployment Architecture

```
┌─────────────────────────────────────────┐
│         PRODUCTION DEPLOYMENT           │
├─────────────────────────────────────────┤
│                                         │
│ Option 1: Docker Container             │
│ ├─ Dockerfile provided                 │
│ ├─ 89.4 MB JAR size                    │
│ ├─ Java 21 base image                  │
│ └─ Ready for registries                │
│                                         │
│ Option 2: Docker Compose               │
│ ├─ Service orchestration               │
│ ├─ PostgreSQL included                 │
│ ├─ Network isolation                   │
│ └─ Volume persistence                  │
│                                         │
│ Option 3: Kubernetes                   │
│ ├─ Deployment manifest                 │
│ ├─ Service definition                  │
│ ├─ ConfigMap for config                │
│ └─ Secret management                   │
│                                         │
│ Option 4: Cloud Platforms              │
│ ├─ AWS Fargate                         │
│ ├─ Azure Container Apps                │
│ ├─ Google Cloud Run                    │
│ └─ Heroku                              │
│                                         │
└─────────────────────────────────────────┘
```

---

## 📈 Scalability Considerations

```
┌─────────────────────────────────┐
│    SCALABILITY FEATURES         │
├─────────────────────────────────┤
│                                 │
│ ✅ Stateless Design             │
│    No session affinity needed   │
│                                 │
│ ✅ Horizontal Scaling           │
│    Multiple instances possible  │
│                                 │
│ ✅ JWT Authentication           │
│    Distributed token support    │
│                                 │
│ ✅ Database Optimization        │
│    Indexed queries, proper ORM  │
│                                 │
│ ✅ Async Capability             │
│    WebFlux ready (optional)     │
│                                 │
│ ✅ Caching Ready                │
│    Redis integration possible   │
│                                 │
│ ✅ Load Balancer Compatible     │
│    No sticky sessions needed    │
│                                 │
│ ✅ Rate Limiting Ready          │
│    OTP limits implemented       │
│                                 │
└─────────────────────────────────┘
```

---

This architecture provides a robust, scalable, and secure authentication microservice!
