# VOLTWAY Security

## Implemented

- Spring Security is enabled.
- Passwords for local users are BCrypt-hashed at startup.
- Protected booking routes require authentication.
- Request DTOs use Bean Validation.
- JPA repositories use parameterized queries.
- Booking retries use server-side idempotency keys.
- Prices and availability are read from server-side station/charger data.
- CORS, CSRF, JWT, refresh-token rotation, rate limiting, webhook verification, and audit persistence remain explicit production work rather than implied completion.

## Local credentials

The local baseline includes `demo@voltway.local` and `admin@voltway.local`, both with the temporary password `change-me`. These are development-only accounts. Do not use them in any shared environment.

## Persistent-account and JWT transition

Current authentication is prototype-only: in-memory Basic users do not provide registration, durable account records, refresh-token rotation, account lifecycle, or production session management. The intended transition is to add a `users` table and Flyway migration, store BCrypt password hashes, implement registration/login/password change with validation and rate limits, issue short-lived signed access tokens plus hashed/rotating refresh tokens, revoke tokens on logout/deactivation, and replace `UserDetailsService` with a database-backed implementation. Add role/ownership integration tests before moving the garage off Basic auth. Keep existing owner scoping based on the authenticated principal and never accept owner IDs from request bodies.

## Device and provider safety

No code in this repository accesses real hardware, enumerates local devices, opens Bluetooth/USB connections, or attempts operator authentication. OCPP and vehicle telemetry must be implemented as consented, configured adapters with scoped credentials and health checks. A simulated session must always be labeled simulated.

## Deployment requirements

Use a secret manager for database credentials, JWT keys, payment secrets, and provider tokens. Add TLS termination, secure headers, strict CORS allowlists, account lockout, structured audit events, webhook signature validation, dependency scanning, backups, and incident response before production use.

