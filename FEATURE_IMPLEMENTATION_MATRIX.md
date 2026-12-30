# VOLTWAY Feature Implementation Matrix

Status values: `COMPLETE`, `PARTIALLY COMPLETE`, `SIMULATED`, `REQUIRES API CREDENTIALS`, `REQUIRES HARDWARE`, `NOT IMPLEMENTED`.

| Feature | Module | Status | Backend | Frontend | Database | Tests | External dependency / limitation |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Station discovery | Network | PARTIALLY COMPLETE | Station API returns station and virtual charger records | Map-style network view/list | stations, chargers | Pending | Seed records are labeled demo; map tiles/geocoding provider not connected |
| Route energy calculation | Route | PARTIALLY COMPLETE | Haversine estimate, reserve math, cost, stop ranking | Editable coordinate inputs; vehicle-aware estimates | None yet | 2 unit tests pass | Explicit straight-line estimate, no geocoding/road routing |
| EV vehicle profiles | Vehicle | PARTIALLY COMPLETE | Owner-scoped CRUD with validation | Garage list/add/edit/delete/detail, battery/power fields and account sign-in wired to API | V3/V4 vehicle migrations | Service CRUD/ownership and DTO validation tests pass | Values are user-entered, not verified specs |
| Battery intelligence | Battery | PARTIALLY COMPLETE | Deterministic route energy math | Battery-aware route form | — | Pending | No live vehicle telemetry |
| Charging reservation overlap protection | Booking | PARTIALLY COMPLETE | Principal-scoped create/list/cancel, charger row lock, idempotency-key row lock, overlap query, exact replay and retained cancellation | Reservation form, account booking list and cancellation | bookings, customer status index, V7 idempotency guards | Unit test and PostgreSQL tests pass, including HTTP owner boundaries and concurrency | Verified overlap safety in test DB; seeded stations are demo data |
| Charging session lifecycle | Charging | NOT IMPLEMENTED | Booking only; no session lifecycle | No session controls | — | — | A separately labeled software simulator and adapter boundary remain to be implemented |
| Virtual charger registration/assignment/configuration | Virtual device | PARTIALLY COMPLETE | CRUD-style management API, profile assignment, activity logs | Management API available; dedicated UI pending | V2 virtual fields, profiles, logs | Pending | Simulated health; no physical device access |
| OCPP/hardware control | Integration | REQUIRES HARDWARE | Safe unconnected adapter boundary | Profile configuration UI pending | Integration profiles | Pending | No device is accessed or connected; adapter unverified |
| Payments/invoices/refunds | Billing | NOT IMPLEMENTED | No payment service or API | No payment UI | — | — | Gateway credentials, webhook signing, and payment lifecycle design required |
| Authentication/RBAC | Security | PARTIALLY COMPLETE | Persistent registration/login, BCrypt, HS256 access tokens, rotating hashed refresh tokens in HttpOnly cookie, logout revocation; booking ownership uses principal | Garage restores its session after reload and uses Bearer access tokens | V5 accounts/refresh tokens | PostgreSQL HTTP tests and Playwright reload persistence pass | Recovery, verification, rate limiting, account administration, and production HTTPS deployment checks pending |
| AI assistant | Assistant | SIMULATED | Not yet added | — | — | — | Rule-based provider planned; no imaginary route answers |
| Station owner dashboard | Operator | NOT IMPLEMENTED | — | — | — | — | Next product slice |
| Admin dashboard/audit | Admin | NOT IMPLEMENTED | — | — | — | — | Next product slice |
| WebSocket real-time updates | Realtime | NOT IMPLEMENTED | Dependency declared only | — | — | — | Requires event/session model |
| Docker development stack | DevOps | PARTIALLY COMPLETE | Backend image definition | Frontend image definition | Postgres/Redis configured in compose; isolated tmpfs test DB runs | Test DB runtime verified; full stack build incomplete | Maven dependency prefetch stalled inside backend Docker build |
| API reference | Docs | PARTIALLY COMPLETE | OpenAPI dependency + endpoint doc | — | — | — | Generated UI requires backend run |
| Accessibility/reduced motion | UX | PARTIALLY COMPLETE | — | Labels, responsive layout, reduced motion CSS | — | Pending | Automated a11y audit required |

The matrix is intentionally conservative. A UI placeholder is not recorded as a complete business feature.

