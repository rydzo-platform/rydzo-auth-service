# OAuth2 & Social Login Integration Guide

## Overview

The Rydzo Auth Service supports OAuth2 authentication with multiple social login providers:
- **Google**
- **GitHub** 
- **Microsoft Azure AD**

## Setup Instructions

### 1. Google OAuth2 Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project
3. Enable the "Google+ API"
4. Go to "Credentials" → Create OAuth 2.0 credentials (Web Application)
5. Add authorized redirect URIs:
   ```
   http://localhost:8080/login/oauth2/code/google
   https://your-domain.com/login/oauth2/code/google
   ```
6. Copy Client ID and Client Secret

### 2. GitHub OAuth2 Setup

1. Go to GitHub Settings → Developer settings → OAuth Apps
2. Click "New OAuth App"
3. Fill in application details:
   - **Application name**: Rydzo Auth Service
   - **Homepage URL**: http://localhost:8080
   - **Authorization callback URL**: http://localhost:8080/login/oauth2/code/github
4. Copy Client ID and Client Secret

### 3. Microsoft Azure AD Setup

1. Go to [Azure Portal](https://portal.azure.com/)
2. Navigate to Azure Active Directory → App registrations
3. Click "New registration"
4. Add Redirect URI: `http://localhost:8080/login/oauth2/code/microsoft`
5. Go to Certificates & secrets → Create client secret
6. Copy Client ID and Client Secret

## Configuration

### Environment Variables

Set these environment variables or add to `.env`:

```bash
# Google
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret

# GitHub
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret

# Microsoft
export MICROSOFT_CLIENT_ID=your-microsoft-client-id
export MICROSOFT_CLIENT_SECRET=your-microsoft-client-secret
```

### Docker Compose

```yaml
version: '3.8'

services:
  auth-service:
    environment:
      GOOGLE_CLIENT_ID: ${GOOGLE_CLIENT_ID}
      GOOGLE_CLIENT_SECRET: ${GOOGLE_CLIENT_SECRET}
      GITHUB_CLIENT_ID: ${GITHUB_CLIENT_ID}
      GITHUB_CLIENT_SECRET: ${GITHUB_CLIENT_SECRET}
      MICROSOFT_CLIENT_ID: ${MICROSOFT_CLIENT_ID}
      MICROSOFT_CLIENT_SECRET: ${MICROSOFT_CLIENT_SECRET}
```

## API Endpoints

### OAuth2 Callback
```http
GET /oauth/callback
Authorization: Bearer <oauth-token>

Response:
{
  "provider": "google",
  "auth": {
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "user": {
      "id": 1,
      "email": "user@gmail.com",
      "firstName": "John",
      "lastName": "Doe",
      "role": "USER",
      "emailVerified": true
    }
  }
}
```

### Get User Info
```http
GET /oauth/user-info
Authorization: Bearer <oauth-token>

Response:
{
  "sub": "google-user-id",
  "email": "user@gmail.com",
  "name": "John Doe",
  "picture": "https://lh3.googleusercontent.com/...",
  "provider": "google"
}
```

## Frontend Integration

### 1. HTML Login Page

```html
<!-- Google Login -->
<a href="/oauth2/authorization/google" class="btn btn-google">
  Sign in with Google
</a>

<!-- GitHub Login -->
<a href="/oauth2/authorization/github" class="btn btn-github">
  Sign in with GitHub
</a>

<!-- Microsoft Login -->
<a href="/oauth2/authorization/microsoft" class="btn btn-microsoft">
  Sign in with Microsoft
</a>
```

### 2. JavaScript Implementation

```javascript
async function loginWithOAuth(provider) {
  const redirectUri = `/oauth2/authorization/${provider}`;
  window.location.href = redirectUri;
}

// After OAuth callback, store tokens
function handleOAuthCallback() {
  const response = new URLSearchParams(window.location.search);
  const accessToken = response.get('token');
  const refreshToken = response.get('refresh_token');
  
  localStorage.setItem('accessToken', accessToken);
  localStorage.setItem('refreshToken', refreshToken);
  
  // Redirect to dashboard
  window.location.href = '/dashboard';
}
```

### 3. React Component Example

```jsx
import React from 'react';

export const OAuthLoginButtons = () => {
  const handleOAuthLogin = (provider) => {
    window.location.href = `/oauth2/authorization/${provider}`;
  };

  return (
    <div className="oauth-buttons">
      <button 
        onClick={() => handleOAuthLogin('google')}
        className="btn btn-google"
      >
        Login with Google
      </button>
      <button 
        onClick={() => handleOAuthLogin('github')}
        className="btn btn-github"
      >
        Login with GitHub
      </button>
      <button 
        onClick={() => handleOAuthLogin('microsoft')}
        className="btn btn-microsoft"
      >
        Login with Microsoft
      </button>
    </div>
  );
};
```

## User Auto-Registration

When a user logs in with OAuth2 for the first time:

1. User's email and profile information are retrieved from the OAuth provider
2. A new user account is automatically created
3. Email is marked as verified
4. User role defaults to "USER"
5. User can update profile information later

## Session Management

The OAuth2 session tokens are managed as follows:

- **Access Token**: Valid for 24 hours
- **Refresh Token**: Valid for 7 days
- Tokens are stored in HTTP-only cookies (secure in production)

## Scopes Requested

### Google
- `email`: Access user's email
- `profile`: Access basic profile information

### GitHub
- `user:email`: Access user email information

### Microsoft
- `openid`: OpenID Connect profile
- `profile`: Profile information
- `email`: User email address

## Troubleshooting

### Issue: Redirect URI mismatch
**Solution**: Ensure the redirect URI in the OAuth provider settings matches exactly:
```
http://localhost:8080/login/oauth2/code/{provider}
```

### Issue: CORS errors
**Solution**: CORS is enabled for all origins. In production, update:
```yaml
spring:
  mvc:
    cors:
      allowed-origins: "https://your-domain.com"
```

### Issue: Invalid client ID/secret
**Solution**: Verify credentials are correctly set in environment variables or application.yml

## Production Deployment

### 1. Update OAuth Provider Settings
- Change redirect URIs to production domain
- Use HTTPS only
- Enable PKCE (Proof Key for Code Exchange)

### 2. Security Checklist
- Store client secrets in secure vault (AWS Secrets Manager, Azure Key Vault)
- Use environment variables for credentials
- Enable HTTPS
- Set secure cookie flags
- Implement rate limiting

### 3. Example Production Configuration

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            redirect-uri: https://api.rydzo.com/login/oauth2/code/google
  mvc:
    cors:
      allowed-origins: "https://rydzo.com,https://www.rydzo.com"
```

## Testing OAuth2 Locally

### Using Postman

1. Authorization: OAuth 2.0
2. Get New Access Token
3. Fill in:
   - Token Name: Google OAuth Test
   - Grant Type: Authorization Code
   - Callback URL: http://localhost:8080/login/oauth2/code/google
   - Auth URL: https://accounts.google.com/o/oauth2/v2/auth
   - Access Token URL: https://www.googleapis.com/oauth2/v4/token
   - Client ID: Your Google Client ID
   - Client Secret: Your Google Client Secret
   - Scope: email profile

## Additional Resources

- [OAuth2 Official Documentation](https://oauth.net/2/)
- [Spring Security OAuth2](https://spring.io/projects/spring-security-oauth2-client)
- [Google OAuth2 Documentation](https://developers.google.com/identity/protocols/oauth2)
- [GitHub OAuth2 Documentation](https://docs.github.com/en/developers/apps/building-oauth-apps)
- [Microsoft Identity Platform](https://docs.microsoft.com/en-us/azure/active-directory/develop/)
