# VOLTWAY Architecture

## System boundary

VOLTWAY is a modular monolith for the initial product stage. It keeps strong transaction boundaries and provider abstractions without pretending that external hardware or paid services are connected.

```text
React/Vite console
       |
REST / WebSocket boundary
       |
Spring Boot API
  | route + battery domain
  | booking transaction boundary
  | auth / validation / audit boundary
       |
PostgreSQL + Flyway       Redis (reserved for cache/rate limit)
       |
Provider ports: maps, routing, payments, AI, OCPP
```

## Current implementation

- `station`: station and charger aggregates, status and demo-data labeling.
- `route`: Haversine distance, energy requirement, reserve check, and explainable stop ranking.
- `booking`: idempotency-key handling, pessimistic charger lock, overlap query, and database time-order constraint.
- `virtual device`: software charger registration, station assignment, configuration, integration-profile assignment, and simulated activity logs.
- `api`: versioned REST controllers with validation and consistent error responses.
- `config`: explicit local seed data and local-only basic-auth users.
- `frontend`: premium responsive console with visible data-mode badges and a graceful offline demo fallback.
- `vehicle`: authenticated garage CRUD with account ownership derived from the principal; persistent account/JWT authentication is implemented.
- `booking`: authenticated reservations derive the customer from the Bearer principal, lock the virtual charger while checking overlap, support idempotent retries, and retain cancellation status.

## Integration policy

The application never scans for, probes, or automatically connects to physical devices. Future OCPP, vehicle telemetry, traffic, payment, AI, and map integrations must be injected through explicit provider adapters with credentials and operator consent. Until then, the application exposes simulation/demo states only.

## Planned boundaries

- `MapProvider`: geocoding, station import, and map tiles.
- `RoutingProvider`: route geometry, traffic, elevation, and road closures.
- `ChargingOperatorGateway`: OCPP/operator API commands and telemetry.
- `PaymentGateway`: payment intent, webhook verification, refund, and reconciliation.
- `AssistantProvider`: optional language model; financial and battery values remain deterministic services.
- `NotificationGateway`: email/SMS/push adapters.

Virtual device operations change VOLTWAY database records only. The `IntegrationAdapter` boundary and safe unconnected default expose configuration status without opening physical device or provider connections.

