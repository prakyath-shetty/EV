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

## Device and provider safety

No code in this repository accesses real hardware, enumerates local devices, opens Bluetooth/USB connections, or attempts operator authentication. OCPP and vehicle telemetry must be implemented as consented, configured adapters with scoped credentials and health checks. A simulated session must always be labeled simulated.

## Deployment requirements

Use a secret manager for database credentials, JWT keys, payment secrets, and provider tokens. Add TLS termination, secure headers, strict CORS allowlists, account lockout, structured audit events, webhook signature validation, dependency scanning, backups, and incident response before production use.

