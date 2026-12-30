# VOLTWAY Feature Implementation Matrix

Status values: `COMPLETE`, `PARTIALLY COMPLETE`, `SIMULATED`, `REQUIRES API CREDENTIALS`, `REQUIRES HARDWARE`, `NOT IMPLEMENTED`.

| Feature | Module | Status | Backend | Frontend | Database | Tests | External dependency / limitation |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Station discovery | Network | PARTIALLY COMPLETE | Station API + seed data | Map-style network view/list | stations, chargers | Pending | Demo coordinates; map tiles/provider not connected |
| Route energy calculation | Route | PARTIALLY COMPLETE | Haversine estimate, reserve math, cost, stop ranking | Editable coordinate inputs; vehicle-aware estimates | None yet | 2 unit tests pass | Explicit straight-line estimate, no geocoding/road routing |
| EV vehicle profiles | Vehicle | PARTIALLY COMPLETE | Owner-scoped CRUD with validation | Garage list/add/edit/delete/detail, battery/power fields and account sign-in wired to API | V3/V4 vehicle migrations | Service CRUD/ownership and DTO validation tests pass | Values are user-entered, not verified specs |
| Battery intelligence | Battery | PARTIALLY COMPLETE | Deterministic route energy math | Battery-aware route form | — | Pending | No live vehicle telemetry |
| Charging reservation overlap protection | Booking | PARTIALLY COMPLETE | Transaction, row lock, overlap query, idempotency | UI route exists; booking UI pending | bookings + constraints | Pending | Requires integration tests |
| Charging session lifecycle | Charging | SIMULATED | Not yet added | Not yet added | — | — | Simulator/OCPP boundary required |
| Virtual charger registration/assignment/configuration | Virtual device | PARTIALLY COMPLETE | CRUD-style management API, profile assignment, activity logs | Management API available; dedicated UI pending | V2 virtual fields, profiles, logs | Pending | Simulated health; no physical device access |
| OCPP/hardware control | Integration | REQUIRES HARDWARE | Safe unconnected adapter boundary | Profile configuration UI pending | Integration profiles | Pending | No device is accessed or connected; adapter unverified |
| Payments/invoices/refunds | Billing | REQUIRES API CREDENTIALS | Not yet added | Not yet added | — | — | Gateway credentials and webhook signing required |
| Authentication/RBAC | Security | PARTIALLY COMPLETE | Persistent registration/login, BCrypt, HS256 access tokens, rotating hashed refresh tokens, logout revocation | Garage uses Bearer tokens and refreshes expired access tokens in memory | V5 accounts/refresh tokens | 3 auth service/token tests pass; database integration pending | Recovery, verification, rate limiting, secure refresh cookie, browser-reload session, and role admin pending |
| AI assistant | Assistant | SIMULATED | Not yet added | — | — | — | Rule-based provider planned; no imaginary route answers |
| Station owner dashboard | Operator | NOT IMPLEMENTED | — | — | — | — | Next product slice |
| Admin dashboard/audit | Admin | NOT IMPLEMENTED | — | — | — | — | Next product slice |
| WebSocket real-time updates | Realtime | NOT IMPLEMENTED | Dependency declared only | — | — | — | Requires event/session model |
| Docker development stack | DevOps | PARTIALLY COMPLETE | Backend image definition | Frontend image definition | Postgres/Redis planned in compose | Pending | Runtime not executed |
| API reference | Docs | PARTIALLY COMPLETE | OpenAPI dependency + endpoint doc | — | — | — | Generated UI requires backend run |
| Accessibility/reduced motion | UX | PARTIALLY COMPLETE | — | Labels, responsive layout, reduced motion CSS | — | Pending | Automated a11y audit required |

The matrix is intentionally conservative. A UI placeholder is not recorded as a complete business feature.

