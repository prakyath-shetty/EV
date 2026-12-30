# VOLTWAY Testing Report

## Current evidence

| Area | Result | Evidence |
| --- | --- | --- |
| Repository inspection | PASS | Empty repository confirmed before implementation |
| Docker Compose configuration | PASS | `docker compose config` completed successfully |
| Frontend source | REVIEWED | Vite/React source and responsive CSS added |
| Backend source | REVIEWED | Spring Boot services, validation, locking, and migrations added |
| Maven compile/test | NOT RUN | Maven is not installed in the current environment |
| npm install/build | BLOCKED | Dependency installation could not complete in the current environment |
| Container smoke test | NOT RUN | Docker runtime was not invoked |

## Maven follow-up

Apache Maven 3.9.11 runs from the project-local `.tools` directory using Java's classworlds entry point. Java is Microsoft OpenJDK 25.0.5. The first dependency attempt failed on DNS/certificate validation; dependency downloads later completed sufficiently to compile and run tests. Mockito self-attachment failed on this JDK, so the route unit tests were changed to inject a station list supplier and no longer use Mockito.

| Command | Result | Evidence |
| --- | --- | --- |
| `clean compile` | PASS | 33 production source files compiled with Java release 21 |
| `test` | PASS | 2 tests, 0 failures/errors after removing Mockito reliance |
| `verify` | BLOCKED | JAR packaging plugin could not resolve descriptors for `file-management:3.1.0`, `maven-archiver:3.6.2`, and `plexus-archiver:4.9.2`; retry with escalation produced the same result |

The H2 dependency was removed because Maven Central trust/DNS failures made it an avoidable local blocker. Replaced it with a dependency-free in-memory repository test. Latest `test` run compiled all 33 production sources and 3 test source files, then passed 4 tests (2 route, 1 vehicle service CRUD/ownership, 1 DTO validation). `clean test` first hit a Windows lock while deleting `backend/target`; a subsequent non-clean `test` completed successfully.

`verify` remains blocked at JAR packaging. Maven Central `.lastUpdated` records show `certificate_unknown` / `PKIX path building failed` for the three packaging POMs; attempts can also fail earlier with DNS `No such host is known`. Maven settings.xml was not present in the user Maven directory. Windows-ROOT trust did not resolve the repository failures.

Frontend production build remains unverified: npm install attempts did not complete in this environment, and `node_modules` is not available.

Maven Central certificate validation was not disabled. The remaining verify failure is in packaging dependency resolution, not Java compilation or the executed tests.

## Required automated tests next

1. Unit-test Haversine calculations, reserve math, and stop ranking.
2. Integration-test Flyway, station seeding, and booking overlap rejection.
3. Run a concurrency test with two transactions attempting the same charger interval.
4. Test idempotent retries return the original booking.
5. Add frontend component tests for loading, backend mode, demo fallback, and reduced motion.
6. Add Playwright flows for route planning and reservation failure/success.

This document does not claim passing tests that could not be executed in the available environment.

