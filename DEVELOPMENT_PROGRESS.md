# VOLTWAY Development Progress

## 2026-12-29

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
- Installed project-local Maven 3.9.11 and confirmed it launches. `clean compile` passed; `test` passed (2 tests) after removing Mockito's JDK self-attach dependency. `verify` remains blocked because the Maven JAR plugin cannot resolve three artifact descriptors from Maven Central.
- Added vehicle garage details migration V4, authenticated garage UI/API wiring, route selection from garage data, and H2 persistence tests for CRUD and owner isolation. Maven Central certificate validation currently blocks H2 dependency resolution locally, so these new tests have not executed.
- Implemented the garage as a responsive account-scoped UI with add/edit/delete confirmation, details, battery and power specifications, empty/error/success states. Added cross-origin support for the Vite local origin.
- `docker compose config` passes.
- Frontend package JSON parses; npm dependency installation/build is blocked by the current package-registry environment.
- Maven compile/test remains pending because Maven is not installed; no unexecuted check is marked as passed.

## Next implementation slice

Add authenticated user/vehicle aggregates, charging-session simulation with WebSocket updates, payment demo provider, station-owner/admin read models, and focused tests. Each slice should update the feature matrix and testing report.

