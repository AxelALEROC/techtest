# API Documentation

## Overview

Users management REST API built with Spring Boot.

- In-memory storage (no database)
- CRUD for users
- Login (`username = tax_id`)
- Filtering and sorting on `GET /users`
- Consistent error responses (`400/401/404/409`)

Base URL (local):

- `http://localhost:8080`

## Authentication

There is no token/session auth in this technical test.

- `POST /login` validates credentials
- `username` must be the user's `tax_id`

## User Response Contract (sanitized)

API responses never include `password`.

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

## Endpoints

## `POST /users`

Creates a user.

Behavior:

- Generates `id` (`UUID`)
- Encrypts `password` before storage (AES-256)
- Generates `created_at` in Madagascar timezone
- Validates `phone` and `tax_id`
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

## `GET /users`

Lists users, optionally filtered and/or sorted.

Query parameters:

- `sortedBy` (optional)
  - allowed: `email`, `id`, `name`, `phone`, `tax_id`, `created_at`
- `filter` (optional)
  - format: `field+operator+value`
  - operators:
    - `co` (contains)
    - `eq` (equals)
    - `sw` (starts with)
    - `ew` (ends with)

Rule when both are provided:

- Filter first, then sort

Success:

- `200 OK`

Errors:

- `400 Bad Request` (invalid filter/sort field/operator/syntax)

Examples:

- `GET /users`
- `GET /users?sortedBy=name`
- `GET /users?filter=name+co+an`
- `GET /users?filter=name+co+an&sortedBy=name`

## `PATCH /users/{id}`

Partial update of a user.

Rules:

- `id` cannot be changed
- `created_at` is preserved
- `password` is preserved (not patchable in this endpoint)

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
  "phone": "+525512345678",
  "tax_id": "MOPA800101AB1",
  "addresses": [
    {
      "street": "Av. Reforma 100",
      "city": "Ciudad de Mexico",
      "state": "CDMX",
      "country": "Mexico",
      "zip_code": "06600"
    }
  ]
}
```

## `DELETE /users/{id}`

Deletes a user.

Success:

- `204 No Content`

Errors:

- `404 Not Found`

## `POST /login`

Validates credentials using:

- `username` = `tax_id`
- `password` = plain text input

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

All mapped errors return a consistent body:

```json
{
  "timestamp": "2026-02-26T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid filter syntax. Expected 'field+op+value'. Received: name+eq+",
  "path": "/users"
}
```

Mapped statuses:

- `400` invalid input / validation / filter / sort
- `401` invalid credentials
- `404` user not found
- `409` duplicate `tax_id`

## OpenAPI / Swagger (dev only)

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Postman

Ready-to-import files are available in `docs/`:

- `docs/Chakray Tech Test - Users API.json`
- `docs/Chakray Tech Test - Users API (dev).postman_environment.json`
- `docs/Chakray Tech Test - Users API (prod).postman_environment.json`
