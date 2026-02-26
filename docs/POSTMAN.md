# Postman Guide

## Included Files

The project includes a curated Postman package under `docs/`:

- `docs/Chakray Tech Test - Users API.json`
- `docs/Chakray Tech Test - Users API (dev).postman_environment.json`
- `docs/Chakray Tech Test - Users API (prod).postman_environment.json`

## What Is Included in the Collection

The collection is organized into runnable folders:

- `Health`
- `Dev Flow (seeded users)`
- `CRUD Flow (works in dev or prod)`
- `Error Cases`

It also includes:

- valid request payloads (no `"string"` placeholders)
- example responses with correct status codes
- Postman test scripts
- `userId` auto-capture after `POST /users`

## Import Steps

1. Open Postman
2. Click `Import`
3. Import:
   - the collection JSON
   - one environment (`dev` or `prod`)
4. Select the environment from the top-right environment selector

## Environment Variables

Both environments include:

- `baseUrl`
- `userId`
- `devTaxId`
- `devPassword`
- `newTaxId`
- `newPassword`

Notes:

- `userId` is populated automatically by the `POST /users (create valid)` request script
- `devTaxId` / `devPassword` are for the seeded user flow

## Using the `dev` Environment

Use this when running the app with:

- `SPRING_PROFILES_ACTIVE=dev`

Expected behavior:

- Seed users exist
- `POST /login (seeded user success)` works immediately

Recommended order:

1. `GET /actuator/health`
2. `POST /login (seeded user success)`
3. `GET /users (list)`
4. `POST /users (create valid)` (captures `userId`)
5. `PATCH /users/{id} (valid partial update)`
6. `DELETE /users/{id} (delete existing)`
7. `Error Cases` folder

Seeded credentials:

- `username`: `MOPA800101AB1`
- `password`: `Pass1234!`

## Using the `prod` Environment

Use this when running the app with:

- `SPRING_PROFILES_ACTIVE=prod`
- valid `APP_CRYPTO_KEY_B64`

Important:

- Seeder is disabled in `prod`
- `Dev Flow (seeded users)` is not expected to work unless you set `devTaxId` / `devPassword` to an existing user

Recommended order:

1. `GET /actuator/health`
2. `POST /users (create valid)` (captures `userId`)
3. `POST /login (invalid credentials -> 401)` (optional negative test)
4. `PATCH /users/{id} (valid partial update)`
5. `DELETE /users/{id} (delete existing)`
6. `Error Cases` folder (adjust `devTaxId` if testing duplicate/login errors)

## Included Postman Tests (scripts)

Examples of automated checks included in requests:

- `POST /users (create valid)`
  - asserts `201`
  - asserts response is sanitized (no `password`)
  - stores `id` into `userId`
- `PATCH /users/{id} (valid partial update)`
  - asserts `200`
  - checks returned `id` matches `userId`
- `DELETE /users/{id} (delete existing)`
  - asserts `204`
- Error cases
  - assert expected status (`400/401/404/409`)
  - validate basic `ErrorResponse` fields

## Common Issues

## `Invalid cURL request` when importing

Cause:

- Pasting a URL into Postman's `Text`/cURL parser instead of importing as a link/file

Fix:

- Import the JSON files directly (`File`), or use `Import` -> `Link` for `http://localhost:8080/v3/api-docs`

## `POST /login (seeded user success)` fails in `prod`

Cause:

- No seeded users in `prod`

Fix:

- Run `POST /users (create valid)` first, then login with that user's credentials

## `PATCH /users/{id}` or `DELETE /users/{id}` fails because `userId` is empty

Cause:

- `POST /users (create valid)` was not run first
- or its script did not execute

Fix:

- Run `POST /users (create valid)` and confirm `userId` is set in collection/environment variables

## Delivery Tip

When sharing the technical test, include:

- the collection file
- both environments
- a short note:
  - use `dev` for fastest evaluation (seeded login)
  - use `prod` to validate config and no-seeder behavior
