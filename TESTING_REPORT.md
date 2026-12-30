# VOLTWAY Testing Report

## Current evidence

| Area | Result | Evidence |
| --- | --- | --- |
| Repository inspection | PASS | Empty repository confirmed before implementation |
| Docker Compose configuration | PASS | `docker compose config` completed successfully |
| Frontend source | REVIEWED | Vite/React source and responsive CSS added |
| Backend source | REVIEWED | Spring Boot services, validation, locking, and migrations added |
| Maven compile/test | PASS | Latest `test` run compiled 42 production sources and passed all 6 tests |
| npm install/build | BLOCKED | Dependency installation could not complete in the current environment |
| Container smoke test | NOT RUN | Docker runtime was not invoked |

## Maven follow-up

Apache Maven 3.9.11 runs from the project-local `.tools` directory using Java's classworlds entry point. Java is Microsoft OpenJDK 25.0.5. The first dependency attempt failed on DNS/certificate validation; dependency downloads later completed sufficiently to compile and run tests. Mockito self-attachment failed on this JDK, so the route unit tests were changed to inject a station list supplier and no longer use Mockito.

| Command | Result | Evidence |
| --- | --- | --- |
| `clean compile` | BLOCKED ON LATEST RUN | Windows could not delete a locked `backend/target/test-classes/com/voltway/vehicle` directory; subsequent `test` compiled all production sources successfully |
| `test` | PASS | 6 tests, 0 failures/errors: token, route, vehicle service ownership/CRUD, DTO validation |
| `verify` | BLOCKED | JAR packaging plugin could not resolve descriptors for `file-management:3.1.0`, `maven-archiver:3.6.2`, and `plexus-archiver:4.9.2`; retry with escalation produced the same result |

The H2 dependency was removed because Maven Central trust/DNS failures made it an avoidable local blocker. Replaced it with a dependency-free in-memory repository test. Latest `test` run compiled all 33 production sources and 3 test source files, then passed 4 tests (2 route, 1 vehicle service CRUD/ownership, 1 DTO validation). `clean test` first hit a Windows lock while deleting `backend/target`; a subsequent non-clean `test` completed successfully.

`verify` remains blocked at JAR packaging. Maven Central `.lastUpdated` records show `certificate_unknown` / `PKIX path building failed` for the three packaging POMs; attempts can also fail earlier with DNS `No such host is known`. Maven settings.xml was not present in the user Maven directory. Windows-ROOT trust did not resolve the repository failures.

Latest backend `test` run passed 7 tests: 1 auth-service registration/login/refresh-rotation/revocation test, 2 JWT token tests, 2 route tests, 1 vehicle service CRUD/ownership test, and 1 DTO validation test. Compilation included 42 production sources and 5 test sources.

Frontend production build remains unverified: npm registry DNS lookup returned `ENOTFOUND registry.npmjs.org`; an escalated npm install attempt produced no package completion and was stopped. `node_modules` is unavailable.

Maven Central certificate validation was not disabled. The remaining verify failure is in packaging dependency resolution, not Java compilation or the executed tests.

## Required automated tests next

1. Integration-test Flyway, account registration/login/refresh rotation, station seeding, and booking overlap rejection.
2. Run a concurrency test with two transactions attempting the same charger interval.
3. Test idempotent booking retries return the original booking.
4. Add frontend component tests for loading, auth, backend mode, errors, and reduced motion.
5. Add Playwright flows for registration, garage CRUD, route planning, and booking rejection/success.

This document does not claim passing tests that could not be executed in the available environment.

