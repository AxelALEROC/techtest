# Testing Guide

## Overview

The project includes tests at multiple levels:

- Unit tests (validators, parser, sorting/filtering, crypto)
- Service unit tests with mocks (`DefaultUserService`)
- Controller tests with `MockMvc`
- Spring context smoke test (`@SpringBootTest`)

## Requirements

- Java 17+
- PowerShell (Windows examples below)

## Run All Tests

```powershell
.\mvnw.cmd test
```

This runs:

- unit tests
- service tests
- controller tests
- context load test (`TechtestApplicationTests`)

## Run a Single Test Class

```powershell
.\mvnw.cmd -Dtest=DefaultUserServiceTest test
```

## Run Multiple Test Classes (PowerShell)

Use quotes when passing multiple classes separated by commas.

```powershell
.\mvnw.cmd "-Dtest=UserControllerCreateTest,UserControllerListTest" test
```

## Recommended Test Groups

## Validators / Query Logic

```powershell
.\mvnw.cmd "-Dtest=PhoneValidatorTest,TaxIdValidatorTest,UserFilterParserTest,SupportedFieldUserFilterProcessorTest,WhitelistedUserSortProcessorTest" test
```

## Service Orchestration

```powershell
.\mvnw.cmd -Dtest=DefaultUserServiceTest test
```

## Controllers (MockMvc)

```powershell
.\mvnw.cmd "-Dtest=UserControllerCreateTest,UserControllerLoginTest,UserControllerPatchTest,UserControllerDeleteTest,UserControllerListTest" test
```

## Spring Context Smoke Test

```powershell
.\mvnw.cmd -Dtest=TechtestApplicationTests test
```

Notes:

- The context test runs with `dev` profile
- This avoids needing to manually provide `APP_CRYPTO_KEY_B64` during tests

## What Is Covered

## Unit Tests

- Phone normalization and validation
- RFC/taxId normalization and validation
- Filter parsing and syntax handling
- Filter operators and field whitelist
- Sort whitelist and invalid sort handling
- AES-256 crypto service round-trip and invalid key handling
- Madagascar timestamp formatting/timezone behavior

## Service Tests (`DefaultUserServiceTest`)

- Unique `tax_id` rule
- Phone validator integration
- RFC/taxId validator integration
- Crypto usage on create/login
- `created_at` generation integration

## Controller Tests (`MockMvc`)

- `POST /users`
- `GET /users`
- `PATCH /users/{id}`
- `DELETE /users/{id}`
- `POST /login`

Including:

- success responses
- error responses (`400/401/404/409`)
- password sanitization in serialized responses

## Troubleshooting (Windows)

## `target/` file lock during build/package

Symptoms:

- `clean` or `package` fails because Maven cannot delete files in `target/`

Common cause:

- App still running with `spring-boot:run` / DevTools
- Another process (IDE tooling) holding files in `target/`

Fix:

1. Stop the app (`Ctrl + C`)
2. Close any lingering Java processes/terminals
3. Retry:

```powershell
.\mvnw.cmd clean test
```

## Need full error logs

Use Maven verbose modes:

```powershell
.\mvnw.cmd -e test
```

or

```powershell
.\mvnw.cmd -X test
```

## Pre-Delivery Check

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean package
```
