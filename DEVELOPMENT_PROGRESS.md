# VOLTWAY Development Progress

## 2026-12-30

- Inspected workspace: no existing implementation or commits were present.
- Added Spring Boot/Java 21 backend baseline with Flyway schema, station/charger entities, deterministic route planning, and transaction-safe reservations.
- Added visible demo/provider boundary handling; no device access or automatic hardware connection is performed.
- Added Vite/React responsive console with charging network, route intelligence, and honest data-mode labels.
- Added Dockerfiles, environment template, repository documentation, and CI-ready project layout.
- Added the eight requested living documents.
- Added software-only virtual charger registration, assignment/unassignment, configuration, integration profiles, and simulated activity log APIs.
- Added explicit integration adapter boundary with a safe unconnected default; profile assignment cannot initiate device connections.
- Added persisted vehicle garage CRUD with ownership derived from authenticated principal and database field constraints.
- Corrected route output to identify straight-line distance explicitly and removed the misleading road-distance multiplier.
- Installed project-local Maven 3.9.11 and confirmed it launches. With Java using the Windows root certificate store (certificate validation remains enabled), earlier `clean compile`, `test`, and `verify` passed. After booking work, the latest `clean compile` was blocked by a Windows target-directory lock; `test` and `verify` both recompiled as needed and passed all 8 tests.
- Added vehicle garage details migration V4, authenticated garage UI/API wiring, route selection from garage data, dependency-free vehicle CRUD/ownership service tests, and DTO validation coverage.
- Implemented the garage as a responsive account-scoped UI with add/edit/delete confirmation, details, battery and power specifications, empty/error/success states. Added cross-origin support for the Vite local origin.
- Added persistent user accounts with BCrypt passwords, customer registration/login, signed short-lived HS256 access tokens, hashed rotating refresh tokens, logout revocation, Bearer filtering, and an environment-secret guard for non-local profiles. The garage now registers and signs in through these APIs.
- Latest backend test run passed 7 tests, including auth registration/login/rotation/revocation service coverage. Maven packaging dependencies resolved through normal Maven Central resolution with the Windows root certificate store.
- `docker compose config` passes.
- Installed frontend dependencies using Node's system CA store and passed the TypeScript/Vite production build. The first build exposed two nullable session typing errors, which were fixed before the passing build.
- `TESTING_REPORT.md` records successful compile, test, verify, dependency installation, and frontend build results, along with checks still outstanding.
- Tightened booking APIs to derive customer identity from the Bearer principal, scope list/cancel to the account, retain cancellation state, reject mismatched idempotency-key reuse, and reject past reservations. Added available charger options to station data and a responsive reservation/list/cancel frontend.
- Frontend production build passed after the reservation flow was added. Booking tests passed as part of the latest 8-test suite, and Maven verify packaged the updated backend.

## Next implementation slice

Add database-backed authentication and concurrent booking integration tests, then run browser flows and container smoke tests. Do not claim production readiness until persistent-session security, database integration, and deployment checks pass. Provider-backed routing requires a selected provider and credentials.

