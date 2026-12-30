# VOLTWAY Security

## Implemented

- Spring Security is enabled.
- Registered account passwords are BCrypt-hashed before persistence.
- Protected booking routes require authentication.
- Request DTOs use Bean Validation.
- JPA repositories use parameterized queries.
- Booking retries use server-side idempotency keys.
- Prices and availability are read from server-side station/charger data.
- JWT access-token verification and refresh-token rotation are implemented; distributed rate limiting, webhook verification, and audit persistence remain open work.
- Booking customer identity is derived from the Bearer principal. Listing and cancellation are account-scoped; cancellation is retained as a status change. Idempotency keys cannot be replayed across accounts or with different booking details.
- Unauthenticated API access returns 401. PostgreSQL-backed HTTP tests verify missing, invalid, and expired bearer tokens are rejected; attempts to list or cancel another customer's booking do not reveal or modify it.

## Local accounts

Create a customer account through `POST /api/v1/auth/register` or the garage registration form. No built-in shared demo password is provisioned.

## Persistent-account and JWT transition

Accounts persist in `user_accounts` with BCrypt hashes, a role, and enabled state. Login issues a signed 15-minute HS256 access token. Refresh tokens are random, stored only as SHA-256 hashes, rotated under a database row lock, and revocable at logout. The raw refresh token is delivered through an HttpOnly `voltway_refresh` cookie and is omitted from JSON. The cookie is scoped to `/api/v1/auth`, uses Secure and SameSite=None by default, and can be set to insecure SameSite=Lax for local HTTP development with `AUTH_COOKIE_SECURE=false`. Browser tests verify session restoration after reload. Protected APIs accept Bearer tokens. Non-local profiles reject the development signing secret; set a strong `JWT_SECRET`. Still required before production: account recovery, email verification, rate limiting, account deactivation endpoints, audit events, broader authentication integration tests, and deployment verification.

## Device and provider safety

No code in this repository accesses real hardware, enumerates local devices, opens Bluetooth/USB connections, or attempts operator authentication. OCPP and vehicle telemetry must be implemented as consented, configured adapters with scoped credentials and health checks. A simulated session must always be labeled simulated.

## Deployment requirements

Use a secret manager for database credentials, JWT keys, payment secrets, and provider tokens. Add TLS termination, secure headers, strict environment-specific CORS allowlists, account lockout, structured audit events, webhook signature validation, dependency scanning, backups, and incident response before production use.

