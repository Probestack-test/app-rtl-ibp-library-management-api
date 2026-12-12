# JWT User Guide

This service was generated with JWT bearer-token security enabled. JWT is a token format and validation model; it is not a full OAuth2 authorization flow.

## What Was Generated

- Local/dev token generation at `POST /auth/jwt/token`.
- Token validation diagnostics at `POST /auth/jwt/validate`.
- Bearer-token protection for generated business APIs.
- Config-driven RSA key strategy and token settings.

## Public And Protected Endpoints

Public route level:

```text
POST /auth/jwt/token
POST /auth/jwt/validate
/actuator/health/**
/swagger-ui/**
/v3/api-docs/**
```

Protected by default:

```text
all generated business APIs
```

The token endpoint is public at the route level because callers do not have a Bearer token yet. It still requires valid client credentials before issuing a JWT.

## Get A Token

Preferred client authentication uses HTTP Basic:

```bash
curl -X POST http://localhost:8080/auth/jwt/token \
  -u generated-service-client:change-me \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "scope=api.read api.write"
```

Developer-friendly form credentials are also supported:

```bash
curl -X POST http://localhost:8080/auth/jwt/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=generated-service-client&client_secret=change-me&scope=api.read"
```

Example response:

```json
{
  "access_token": "<jwt>",
  "token_type": "Bearer",
  "expires_in": 3600,
  "scope": "api.read api.write"
}
```

## Validate A Token

```bash
curl -X POST http://localhost:8080/auth/jwt/validate \
  -H "Authorization: Bearer <access_token>"
```

Example response:

```json
{
  "valid": true,
  "subject": "generated-service-client",
  "issuer": "http://localhost:8080",
  "audience": ["demo-api"],
  "expiresAt": "2026-05-21T22:00:00Z",
  "scopes": ["api.read", "api.write"]
}
```

## Invalid Token And Access Errors

Generated business APIs are protected before controller logic runs. If a request does not include a valid Bearer token, the request is rejected before it reaches the generated controller or service.

Missing token:

```bash
curl http://localhost:8080/your-api-path
```

Invalid token:

```bash
curl http://localhost:8080/your-api-path \
  -H "Authorization: Bearer invalid-token"
```

Expected `401 Unauthorized` response:

```json
{
  "code": "invalid_access_token",
  "userMessage": "Access Token is invalid",
  "systemMessage": "Bearer Authorization header is missing"
}
```

The `systemMessage` contains a sanitized failure reason such as missing Bearer header, expired token, invalid signature, issuer mismatch, or audience mismatch. The service logs the full exception stack trace with `eventType=SECURITY_TOKEN_VALIDATION_FAILED` or `eventType=SECURITY_REQUEST_REJECTED`. Tokens, client secrets, and authorization headers are masked and are not written to logs.

Invalid client credentials on `POST /auth/jwt/token` return `401 Unauthorized`:

```json
{
  "code": "invalid_client",
  "userMessage": "Client credentials are invalid",
  "systemMessage": "Client credentials are missing or invalid"
}
```

If token generation or validation endpoints are disabled by configuration, the service returns a configuration-specific error such as:

```json
{
  "code": "token_endpoint_disabled",
  "userMessage": "Token endpoint is disabled",
  "systemMessage": "JWT token endpoint is disabled by configuration"
}
```

## Configuration

```properties
app.security.jwt.enabled=${APP_SECURITY_JWT_ENABLED:true}
app.security.jwt.mode=${APP_SECURITY_JWT_MODE:SELF_CONTAINED}
app.security.jwt.issuer=${APP_SECURITY_JWT_ISSUER:http://localhost:8080}
app.security.jwt.audience=${APP_SECURITY_JWT_AUDIENCE:library-management-api}
app.security.jwt.client-id=${APP_SECURITY_JWT_CLIENT_ID:generated-service-client}
app.security.jwt.client-secret=${APP_SECURITY_JWT_CLIENT_SECRET:change-me}
app.security.jwt.default-scopes=${APP_SECURITY_JWT_DEFAULT_SCOPES:api.read,api.write}
app.security.jwt.token-ttl-seconds=${APP_SECURITY_JWT_TOKEN_TTL_SECONDS:3600}
app.security.jwt.token-endpoint-enabled=${APP_SECURITY_JWT_TOKEN_ENDPOINT_ENABLED:true}
app.security.jwt.validate-endpoint-enabled=${APP_SECURITY_JWT_VALIDATE_ENDPOINT_ENABLED:true}
app.security.jwt.protect-api-endpoints=${APP_SECURITY_JWT_PROTECT_API_ENDPOINTS:true}
app.security.jwt.key-strategy=${APP_SECURITY_JWT_KEY_STRATEGY:GENERATED_ON_STARTUP}
app.security.jwt.rsa.private-key-pem=${APP_SECURITY_JWT_RSA_PRIVATE_KEY_PEM:}
app.security.jwt.rsa.public-key-pem=${APP_SECURITY_JWT_RSA_PUBLIC_KEY_PEM:}
app.security.jwt.rsa.key-id=${APP_SECURITY_JWT_RSA_KEY_ID:generated-dev-key}
```

## Configuration Reference

| Property | Purpose | Default |
|----------|---------|---------|
| `app.security.jwt.enabled` | Turns generated JWT security on or off. | `true` |
| `app.security.jwt.mode` | `SELF_CONTAINED` issues and validates local/dev JWTs. | `SELF_CONTAINED` |
| `app.security.jwt.issuer` | Expected issuer claim and local token issuer. | `http://localhost:8080` |
| `app.security.jwt.audience` | Expected audience claim. | `library-management-api` |
| `app.security.jwt.client-id` | Client id required by `/auth/jwt/token`. | `generated-service-client` |
| `app.security.jwt.client-secret` | Client secret required by `/auth/jwt/token`. | `change-me` |
| `app.security.jwt.default-scopes` | Default scopes when request omits scope. | `api.read,api.write` |
| `app.security.jwt.token-ttl-seconds` | Access token lifetime. | `3600` |
| `app.security.jwt.token-endpoint-enabled` | Enables local/dev token generation endpoint. | `true` |
| `app.security.jwt.validate-endpoint-enabled` | Enables validation diagnostics endpoint. | `true` |
| `app.security.jwt.protect-api-endpoints` | Requires Bearer JWT for business APIs. | `true` |
| `app.security.jwt.key-strategy` | `GENERATED_ON_STARTUP` or `STATIC_CONFIG`. | `GENERATED_ON_STARTUP` |
| `app.security.jwt.rsa.private-key-pem` | PKCS#8 private key PEM for `STATIC_CONFIG`. | empty |
| `app.security.jwt.rsa.public-key-pem` | X.509 public key PEM for `STATIC_CONFIG`. | empty |
| `app.security.jwt.rsa.key-id` | JWT `kid` header. | `generated-dev-key` |

## Key Strategies

- `GENERATED_ON_STARTUP`: creates an RSA key pair at application startup. Tokens become invalid after restart.
- `STATIC_CONFIG`: loads RSA PEM keys from configuration. Use this when tokens must survive restarts.

## OAuth2 vs JWT

OAuth2 is an authorization framework and token flow. JWT is a token format and validation model. This JWT option protects APIs with Bearer JWTs and includes a simple local/dev token generator; it does not generate a full OAuth2 authorization server.
