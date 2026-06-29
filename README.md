# task-scheduler-baby

Spring Boot REST API for a task scheduler application.

## Auth endpoints

### Login

`POST /api/auth/login`

```json
{
  "email": "demo@example.com",
  "password": "Password123"
}
```

Successful response:

```json
{
  "accessToken": "generated-token",
  "tokenType": "Bearer",
  "expiresAt": "2026-06-29T12:00:00Z",
  "user": {
    "id": "1",
    "email": "demo@example.com",
    "name": "Demo User"
  }
}
```

### Forgot password

`POST /api/auth/forgot-password`

```json
{
  "email": "demo@example.com"
}
```

Successful response:

```json
{
  "message": "If an account exists for that email, a password reset link will be sent.",
  "resetLink": "http://localhost:8080/reset-password?token=generated-token",
  "expiresInSeconds": 900
}
```

## Run

```bash
mvn spring-boot:run
```

## Test

```bash
mvn test
```
