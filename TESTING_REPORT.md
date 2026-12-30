# VOLTWAY Testing Report

## Verified results

| Check | Result | Evidence |
| --- | --- | --- |
| Backend clean compile | BLOCKED ON LATEST RUN | Maven clean could not delete the locked `backend/target/test-classes/com/voltway/vehicle` directory; the following test run recompiled production and test sources successfully |
| Backend tests | PASS | Latest PostgreSQL-backed `mvn test`: 12 tests passed, 0 failures, 0 errors, 0 skipped |
| Backend verify/package | PASS | Latest PostgreSQL-backed `mvn verify`: 12 tests passed, 0 failures, 0 errors, 0 skipped; executable Spring Boot JAR packaged successfully |
| Frontend dependency install | PASS | `npm install` installed 26 packages using Node's system CA store |
| Frontend production build | PASS | Latest `npm run build`: TypeScript check and Vite production bundle completed |
| Docker Compose validation | PASS | `docker compose config` completed successfully |
| Container runtime smoke test | PARTIAL | Isolated PostgreSQL 16.16 container started and used by integration tests and the browser flow; full multi-container stack build was attempted but Maven dependency prefetch stalled inside Docker, so it was stopped |
| Browser end-to-end flow | PASS | Playwright Chromium completed registration, HttpOnly refresh-cookie reload persistence, garage details and deletion, route estimate, reservation, and cancellation against the real API and PostgreSQL |

## Backend test coverage

The eight unit tests cover auth registration/login/refresh rotation/revocation, JWT token behavior, route planning, vehicle CRUD/ownership, vehicle validation, and booking service behavior. Four PostgreSQL 16.16 integration tests ran successfully against the isolated tmpfs test database: concurrent overlapping reservations produced exactly one success, concurrent identical idempotency retries returned one persisted booking, adjacent slots plus cancel/rebook races preserved the no-overlap invariant, and the HTTP reservation API enforced owner-scoped access and token rejection.

Phase 2 checks confirmed Customer B could not list or cancel Customer A's reservation (list returned no records; foreign cancel returned 404), a spoofed `customerEmail` request field did not change ownership, missing/invalid/expired access tokens were rejected with 401, and the owner could cancel with the cancellation retained in history. Authenticated API identity remains derived from the verified JWT subject.

Refresh tokens are now issued only as an HttpOnly `voltway_refresh` cookie scoped to `/api/v1/auth`; the JSON response contains the short-lived access token and account identity but no refresh token. Production defaults the cookie to Secure and SameSite=None; local HTTP development can set `AUTH_COOKIE_SECURE=false`. A Playwright reload check confirms the browser retains the cookie and restores the signed-in garage after refresh-token rotation.

## Reservation concurrency work

- Booking creation first inserts-or-locks a row keyed by idempotency key, then checks for the original request. Concurrent same-key requests therefore serialize before lookup.
- All create and cancel paths lock the charger row before the overlap decision or booking status change. This provides one resource lock order for requests on the same charger.
- The overlap predicate is strict (`existing.start < requested.end` and `existing.end > requested.start`), allowing adjacent reservations where one ends exactly as another begins.
- Instants are truncated to PostgreSQL's microsecond precision before idempotency comparison and persistence.
- V7 adds the idempotency guard table. All three concurrency properties above passed against PostgreSQL 16.16.
- The integration run found and fixed a Hibernate mapping mismatch for the V5 `CHAR(64)` token hash, a multiple-constructor Spring injection issue, and stale copied V6 migration output. No production migration was rewritten.

To run the database-backed tests with the isolated, temporary PostgreSQL service, start Docker Desktop first, then from the repository root:

```powershell
docker compose --profile integration-test up -d --wait postgres-test
$env:VOLTWAY_TEST_DATABASE_URL = 'jdbc:postgresql://localhost:55433/voltway_test'
$env:VOLTWAY_TEST_DATABASE_USERNAME = 'voltway'
$env:VOLTWAY_TEST_DATABASE_PASSWORD = 'voltway'
```

Run Maven from the repo root using its local launcher (relative paths avoid Java command-line encoding issues in the Japanese workspace path):

```powershell
java '-Djavax.net.ssl.trustStoreType=Windows-ROOT' '-Dclassworlds.conf=.tools\apache-maven-3.9.11\bin\m2.conf' '-Dmaven.home=.tools\apache-maven-3.9.11' '-Dmaven.multiModuleProjectDirectory=.' '-Dmaven.repo.local=.tools\maven-repository' -cp '.tools\apache-maven-3.9.11\boot\plexus-classworlds-2.9.0.jar' org.codehaus.plexus.classworlds.launcher.Launcher -f backend/pom.xml test
```

The test database runs with tmpfs storage and does not share the development database. Stop it when done with `docker compose --profile integration-test stop postgres-test`.

## Run the application

From the repository root, the complete local stack starts with:

```powershell
docker compose up --build
```

For local processes, start PostgreSQL/Redis with Docker Compose, then start the backend from the repository root using the project-local Maven launcher:

```powershell
docker compose up -d postgres redis
$env:AUTH_COOKIE_SECURE = 'false'
java '-Djavax.net.ssl.trustStoreType=Windows-ROOT' '-Dclassworlds.conf=.tools\apache-maven-3.9.11\bin\m2.conf' '-Dmaven.home=.tools\apache-maven-3.9.11' '-Dmaven.multiModuleProjectDirectory=.' '-Dmaven.repo.local=.tools\maven-repository' -cp '.tools\apache-maven-3.9.11\boot\plexus-classworlds-2.9.0.jar' org.codehaus.plexus.classworlds.launcher.Launcher -f backend/pom.xml spring-boot:run
```

In another PowerShell window, start the frontend:

```powershell
Set-Location frontend
$env:NODE_OPTIONS = '--use-system-ca'
npm install
npm run dev
```

For the automated browser journey, leave the API and its PostgreSQL database running, then from `frontend` run:

```powershell
$env:NODE_OPTIONS = '--use-system-ca'
npx playwright install chromium
npm run test:e2e
```

The Playwright config starts and stops its own Vite server. The API must be reachable at `http://localhost:8080` and local HTTP needs `AUTH_COOKIE_SECURE=false` so the browser can store the refresh cookie.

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

1. Add email verification, password recovery/reset, and API rate limiting.
2. Complete the full Compose runtime smoke test after resolving the container Maven dependency prefetch stall.
3. Add automated checks for the refresh-cookie response and production HTTPS cookie settings.

This report records only checks that were executed successfully. It does not claim that VOLTWAY is production-ready.
