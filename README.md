# Users API Tech Test

REST API built with Spring Boot (Java 17) to manage users in memory, with CRUD, login, filtering, sorting, AES-256 password encryption, and consistent error handling.

## Features

- In-memory user repository (no database)
- CRUD endpoints for users
- Login endpoint (`username = tax_id`)
- Filtering (`co`, `eq`, `sw`, `ew`)
- Sorting by whitelist of fields
- AES-256 (AES/GCM/NoPadding) password encryption
- `created_at` generation in Madagascar timezone
- Global error handling (`400/401/404/409`)
- Dev/test startup seeder with 3 example users
- Unit tests + MockMvc controller tests

## Tech Stack

- Java 17
- Spring Boot 4.0.3
- Maven Wrapper (`mvnw`, `mvnw.cmd`)
- Spring Web MVC
- Spring Validation
- JUnit 5 + Mockito + MockMvc

## Architecture (Layered)

- `domain`
  - models, repository interface, business exceptions
- `application`
  - services, validators, query/filter/sort logic
- `infrastructure`
  - in-memory repository, crypto service, time provider, startup seeder
- `presentation`
  - controllers, DTOs, global exception handling

## Project Decisions (implemented)

- Password is stored encrypted and never returned in API responses
- `created_at` is generated only on create and remains immutable
- `tax_id` is normalized (`trim + uppercase`) and must be unique
- Filtering is applied before sorting when both params are provided
- Filtering is case-insensitive for string values
- Phone "AndresFormat" assumption:
  - Accept `10 digits` or `+countryCode` + `10 digits`
  - Normalize spaces, dashes, and parentheses before validation
  - Regex after normalization: `^(\\+\\d{1,3})?\\d{10}$`

## API Endpoints

### `POST /users`

Creates a user.

- Generates `id` (UUID)
- Encrypts `password`
- Generates `created_at`
- Validates phone and RFC (`tax_id`)
- Enforces unique `tax_id`

Success:
- `201 Created`

Errors:
- `400 Bad Request`
- `409 Conflict` (duplicate `tax_id`)

Request example:

```json
{
  "name": "Ana Torres",
  "email": "ana.torres@example.com",
  "password": "Pass1234!",
  "phone": "5512345678",
  "tax_id": "MOPA800101AB1",
  "addresses": [
    {
      "street": "Main St",
      "city": "CDMX",
      "state": "CDMX",
      "country": "MX",
      "zip_code": "01234"
    }
  ]
}
```

Response example (`password` is never returned):

```json
{
  "id": "66666666-6666-6666-6666-666666666666",
  "name": "Ana Torres",
  "email": "ana.torres@example.com",
  "phone": "5512345678",
  "tax_id": "MOPA800101AB1",
  "created_at": "15-01-2024 11:05",
  "addresses": [
    {
      "street": "Main St",
      "city": "CDMX",
      "state": "CDMX",
      "country": "MX",
      "zip_code": "01234"
    }
  ]
}
```

### `GET /users`

Lists users, with optional filtering and sorting.

Query params:

- `sortedBy` (optional)
  - allowed: `email`, `id`, `name`, `phone`, `tax_id`, `created_at`
- `filter` (optional)
  - format: `field+operator+value`
  - operators: `co`, `eq`, `sw`, `ew`

If both are present:
- filter first, then sort

Examples:

- `GET /users`
- `GET /users?sortedBy=name`
- `GET /users?filter=name+co+an`
- `GET /users?filter=name+co+an&sortedBy=name`

Success:
- `200 OK`

Errors:
- `400 Bad Request` (invalid `sortedBy`, `filter` syntax, field, or operator)

### `PATCH /users/{id}`

Partial update.

Rules:

- `id` cannot be changed
- `created_at` is preserved
- `password` is preserved (not patchable via this endpoint)

Success:
- `200 OK`

Errors:
- `400 Bad Request`
- `404 Not Found`
- `409 Conflict` (duplicate `tax_id`)

Request example:

```json
{
  "name": "Ana Updated",
  "email": "ana.updated@example.com",
  "phone": "5512345678",
  "tax_id": "MOPA800101AB1"
}
```

### `DELETE /users/{id}`

Deletes a user.

Success:
- `204 No Content`

Errors:
- `404 Not Found`

### `POST /login`

Authenticates using:

- `username` = `tax_id`
- `password` = plain text input (compared against decrypted stored password)

Success:
- `200 OK` with sanitized `UserResponse`

Errors:
- `401 Unauthorized`

Request example:

```json
{
  "username": "MOPA800101AB1",
  "password": "Pass1234!"
}
```

## Error Response Format

All mapped API errors return a consistent JSON body:

```json
{
  "timestamp": "2026-02-26T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid filter syntax. Expected 'field+op+value'. Received: name+eq+",
  "path": "/users"
}
```

Mapped status codes:

- `400` invalid input / validation / filter / sort
- `401` invalid credentials
- `404` user not found
- `409` duplicate `tax_id`

## Seed Data (`dev` / `test` only)

A startup seeder loads 3 example users only for `dev` and `test` profiles.

Seeder behavior:

- Uses `UserService` (no direct repository access)
- Idempotent by `tax_id` (skips duplicates)

Example credentials for quick manual testing:

- `username`: `MOPA800101AB1`, `password`: `Pass1234!`
- `username`: `GODE561231GR8`, `password`: `Pass1234!`
- `username`: `XAXX010101000`, `password`: `Pass1234!`

## Swagger / OpenAPI (dev only)

Enabled in `dev` profile:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI docs: `http://localhost:8080/v3/api-docs`

Disabled in `prod`.

## Environment Variables

### Common

- `SPRING_PROFILES_ACTIVE` -> `dev` or `prod`
- `SERVER_PORT` -> default `8080`
- `APP_TIMEZONE` -> default `Africa/Antananarivo`

### Crypto (AES-256)

- `APP_CRYPTO_KEY_B64`
  - Required in `prod`
  - Optional in `dev` (there is a default in `application-dev.yml`)
  - Must be valid Base64
  - Must decode to exactly 32 bytes

Generate a valid Base64 key in PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try {
    $rng.GetBytes($bytes)
    [Convert]::ToBase64String($bytes)
}
finally {
    $rng.Dispose()
}
```

## Run Locally

### Development (`dev`)

```powershell
Remove-Item Env:\SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
$env:SPRING_PROFILES_ACTIVE="dev"
.\mvnw.cmd spring-boot:run
```

Dev smoke checks:

- `GET http://localhost:8080/actuator/health` -> `200`
- `GET http://localhost:8080/users` -> `200`
- `POST http://localhost:8080/login` with seeded user -> `200`

### Production (`prod`)

The app will fail to start if `APP_CRYPTO_KEY_B64` is missing or invalid.

```powershell
Remove-Item Env:\SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
Remove-Item Env:\APP_CRYPTO_KEY_B64 -ErrorAction SilentlyContinue

$env:SPRING_PROFILES_ACTIVE="prod"
$env:APP_CRYPTO_KEY_B64="PASTE_GENERATED_BASE64_KEY_HERE"

.\mvnw.cmd spring-boot:run
```

## Docker

### Build image

```bash
docker build -t techtest-users-api .
```

### Run image (dev)

```bash
docker run --rm -p 8080:8080 -e SPRING_PROFILES_ACTIVE=dev techtest-users-api
```

Notes:

- In `dev`, seed users are loaded automatically (`dev/test` profiles only)
- If you run in foreground, stop with `Ctrl + C`
- Because `--rm` is used, the container is removed automatically when it stops

### Run image (prod)

```bash
docker run --rm -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e APP_CRYPTO_KEY_B64=YOUR_BASE64_AES256_KEY \
  techtest-users-api
```

Notes:

- In `prod`, seed users are **not** loaded
- Create a user first with `POST /users`, then test `POST /login`

### Run image (prod) with generated key (PowerShell)

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try {
  $rng.GetBytes($bytes)
  $key = [Convert]::ToBase64String($bytes)
}
finally {
  $rng.Dispose()
}

docker run --rm -p 8080:8080 -e SPRING_PROFILES_ACTIVE=prod -e APP_CRYPTO_KEY_B64="$key" techtest-users-api
```

### Stop a running Docker container

If you started it in foreground (`docker run ...` without `-d`):

- Press `Ctrl + C`

If you started it in detached mode (`-d`):

```bash
docker ps
docker stop <container_id_or_name>
```

### Quick API checks in Docker

#### Dev (`dev`)

Use seeded credentials:

```json
{
  "username": "MOPA800101AB1",
  "password": "Pass1234!"
}
```

#### Prod (`prod`)

Recommended sequence:

1. `POST /users`
2. `POST /login` with the same `tax_id` and password

## Running Tests

### Run all tests

```powershell
.\mvnw.cmd test
```

### Run a single test class

```powershell
.\mvnw.cmd -Dtest=DefaultUserServiceTest test
```

### Run multiple test classes (PowerShell)

Use quotes around `-Dtest` when passing multiple classes separated by commas.

```powershell
.\mvnw.cmd "-Dtest=UserControllerCreateTest,UserControllerListTest" test
```

### What the tests cover

- Unit tests:
  - phone validator
  - tax_id validator
  - filter parser / filtering / sorting
  - AES crypto service
- Service tests:
  - `DefaultUserService` orchestration (validation, uniqueness, crypto, `created_at`)
- Controller tests (MockMvc):
  - `/users` and `/login` success + error cases
- Context test:
  - full Spring context load in `dev`

## Build / Package

### Standard local build

```powershell
.\mvnw.cmd clean package
```

### Windows troubleshooting: file lock in `target/`

Typical symptoms:

- `maven-clean-plugin` cannot delete files under `target/`
- `spring-boot:repackage` cannot rename `target/*.jar`

Common cause:

- The app is still running (`spring-boot:run` / DevTools) or a local process is locking files in `target/`

Fix:

1. Stop the running app (`Ctrl+C`)
2. Close terminals/processes that may still use `target/`
3. Retry:

```powershell
.\mvnw.cmd clean package
```

## Manual Validation Checklist (5 minutes)

1. `.\mvnw.cmd test`
2. Run app in `dev`
3. Check `GET /actuator/health`
4. Check `GET /users` (seeded users present)
5. Check `POST /login` with seeded credentials
6. Create a user with `POST /users`
7. Patch the user with `PATCH /users/{id}`
8. List with `filter` + `sortedBy`
9. Delete with `DELETE /users/{id}`
10. Run `.\mvnw.cmd clean package`
11. (Optional) `docker build -t techtest-users-api .`

## Known Limitations (expected for this test)

- Data is in memory only (no persistence after restart)
- AES encryption is reversible by requirement (real systems should use password hashing)
- `Africa/Antananarivo` may require a JDK tzdb compatibility fallback to `Indian/Antananarivo` in some environments
