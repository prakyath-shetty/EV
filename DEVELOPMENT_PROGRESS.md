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
- Installed project-local Maven 3.9.11 and confirmed it launches. Latest test run compiled 42 production sources and passed 6 tests. `verify` remains blocked because Maven Central certificate/DNS failures prevent resolving three Maven JAR plugin artifact descriptors.
- Added vehicle garage details migration V4, authenticated garage UI/API wiring, route selection from garage data, dependency-free vehicle CRUD/ownership service tests, and DTO validation coverage.
- Implemented the garage as a responsive account-scoped UI with add/edit/delete confirmation, details, battery and power specifications, empty/error/success states. Added cross-origin support for the Vite local origin.
- Added persistent user accounts with BCrypt passwords, customer registration/login, signed short-lived HS256 access tokens, hashed rotating refresh tokens, logout revocation, Bearer filtering, and an environment-secret guard for non-local profiles. The garage now registers and signs in through these APIs.
- Latest backend test run passed 7 tests, including auth registration/login/rotation/revocation service coverage. Frontend package install is blocked by npm registry DNS failure; Maven verify remains blocked by Maven Central trust/DNS failures.
- `docker compose config` passes.
- Frontend package JSON parses; npm dependency installation/build is blocked by the current package-registry environment.
- Maven test is verified; Maven verify and frontend build remain blocked/unverified as recorded in TESTING_REPORT.md.

## Next implementation slice

Add database-backed authentication integration tests and account lifecycle, then implement a real provider-backed route/geocoding adapter and end-to-end garage/route browser flows. Do not claim production readiness until verify, frontend build, database integration, and deployment checks pass.

