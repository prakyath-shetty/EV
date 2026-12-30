# VOLTWAY Testing Report

## Verified results

| Check | Result | Evidence |
| --- | --- | --- |
| Backend clean compile | BLOCKED ON LATEST RUN | Maven clean could not delete the locked `backend/target/test-classes/com/voltway/vehicle` directory; the following test run recompiled production and test sources successfully |
| Backend tests | PASS | Latest `mvn test`: 8 tests passed, 0 failures, 0 errors |
| Backend verify/package | PASS | Latest `mvn verify` completed, ran all 8 tests, and created the Spring Boot executable JAR |
| Frontend dependency install | PASS | `npm install` installed 26 packages using Node's system CA store |
| Frontend production build | PASS | `npm run build`: TypeScript check and Vite production bundle completed |
| Docker Compose validation | PASS | `docker compose config` completed successfully |
| Container runtime smoke test | NOT RUN | Docker services were not started |
| Browser end-to-end flows | NOT RUN | No automated browser flow was run |

## Backend test coverage

The latest eight passing tests cover auth registration/login/refresh rotation/revocation at service level, JWT token behavior, route planning, vehicle service CRUD and ownership checks, vehicle request validation, and booking idempotency/overlap/owner-cancellation behavior. These are service/unit tests; database-backed Flyway and concurrent transaction tests remain outstanding.

## Dependency resolution notes

The repository itself was not missing a Maven repository configuration. Maven Central DNS and TCP connectivity worked, but the Microsoft OpenJDK trust configuration rejected Maven Central's certificate chain (`PKIX path building failed` / `certificate_unknown`) for packaging plugin dependencies. Using Java's Windows root certificate store resolved this while preserving certificate validation:

```powershell
$env:MAVEN_OPTS = '-Djavax.net.ssl.trustStoreType=Windows-ROOT'
```

The project-local Maven launcher was then used for `clean compile`, `test`, and `verify`. No TLS validation was disabled and no JAR was fetched from an untrusted source.

The npm registry resolved normally. Node's default CA configuration rejected the registry certificate with `UNABLE_TO_VERIFY_LEAF_SIGNATURE`; enabling Node's system CA store resolved installation:

```powershell
$env:NODE_OPTIONS = '--use-system-ca'
npm install
npm run build
```

The frontend build initially found two TypeScript nullability errors in token refresh/session assignment. Those were fixed and the production build passed afterward.

## Remaining verification work

1. Rerun clean compile after the Windows target-directory lock clears; non-clean test and verify already recompiled and passed.
2. Add database-backed integration tests for Flyway and account lifecycle.
3. Add concurrent database booking overlap and idempotency tests.
4. Run browser-based registration, garage CRUD, route planning, and booking flows.
5. Start the complete deployment stack and run a container smoke test.

This report records only checks that were executed successfully. It does not claim that VOLTWAY is production-ready.
