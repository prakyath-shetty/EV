# VOLTWAY

VOLTWAY is a commercial-style EV charging and journey-management platform baseline. This repository intentionally separates deterministic business logic from provider and hardware boundaries:

- Station search and route planning work with seeded demonstration data when provider credentials are absent.
- Reservations are enforced transactionally in the backend and reject overlapping charger bookings.
- Station operators can manage virtual charger records, assignments, connector/power/status settings, integration profiles, and simulated activity history through the authenticated API.
- Customers can reserve an available virtual charger, view their own reservations, and cancel them; identity comes from the account token and reservations do not initiate charging.
- Charging sessions are simulation-only until an OCPP-compatible operator integration is configured and tested.
- Payments, invoices, and refunds are not implemented; no card data is accepted or stored.
- The assistant is rule-based by default and delegates important calculations to backend services.

## Repository layout

| Path | Purpose |
| --- | --- |
| `backend/` | Spring Boot 3 / Java 21 API and domain services |
| `frontend/` | Vite + React + TypeScript premium dashboard shell |
| `infra/` | Prometheus configuration |
| `.github/workflows/` | CI pipeline |
| `FEATURE_IMPLEMENTATION_MATRIX.md` | Feature audit and honest status tracking |

## Run locally

Prerequisites: Java 21+, Maven 3.9+, Node 20+, npm 10+, and Docker Desktop (optional).

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Without Docker:

```powershell
cd backend
mvn spring-boot:run

cd ..\frontend
npm install
npm run dev
```

The API is exposed at `http://localhost:8080`, Swagger UI at `/swagger-ui.html`, and the frontend at `http://localhost:5173`.

Create a local customer account from the garage screen or with `POST /api/v1/auth/register`. Configure `JWT_SECRET` before any non-local deployment.

## Engineering documents

See `ARCHITECTURE.md`, `DATABASE_DESIGN.md`, `API_DOCUMENTATION.md`, `SECURITY.md`, `DEPLOYMENT.md`, `TESTING_REPORT.md`, and `DEVELOPMENT_PROGRESS.md` for the living design and delivery record.

