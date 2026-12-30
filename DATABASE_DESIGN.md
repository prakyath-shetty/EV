# VOLTWAY Database Design

## Implemented schema

`V1__initial_schema.sql` creates `stations`, `chargers`, and `bookings`; `V2__virtual_device_management.sql` adds virtual charger identifiers/health, integration profiles, and activity logs; `V3__vehicle_garage.sql` adds owner-scoped EV records; `V4__vehicle_garage_details.sql` adds nickname, registration label, current battery, and separate AC/DC power. Schemas use UUID identifiers, foreign keys, UTC timestamps, indexes, and checks for valid numeric ranges and booking intervals.
`V5__persistent_accounts_and_refresh_tokens.sql` adds durable account identities and hashed refresh-token records with expiry/revocation state.

| Table | Important fields | Relationship |
| --- | --- | --- |
| `stations` | name, address, latitude, longitude, status, price_per_kwh, demo_data | one station has many chargers |
| `chargers` | station_id, connector_type, max_power_kw, status, version | one charger has many bookings |
| `bookings` | charger_id, customer_email, starts_at, ends_at, status, idempotency_key | reservation for one charger/time interval |
| `integration_profiles` | name, integration_type, provider, configuration, enabled, operational_status | software integration settings; no connection implied |
| `device_activity_logs` | charger_id, event_type, detail, simulated, occurred_at | audit trail for virtual charger management |

## Reservation integrity

The service locks the charger row with `PESSIMISTIC_WRITE` inside a transaction, checks overlap using `starts_at < requested_end AND ends_at > requested_start`, and relies on a unique idempotency key for safe client retries. The application check is complemented by a time-order database constraint. A future PostgreSQL exclusion constraint using `tstzrange` should be added when the booking model supports all non-confirmed states and recurring reservations.

## Planned entities

Users/roles, vehicles/specifications, charging sessions, payments/invoices, route plans/stops, reviews, notifications, audit events, fleet organizations/drivers, maintenance records, and provider health events are intentionally not represented as fake complete tables yet. Each should arrive with a migration, ownership rules, indexes, retention policy, and tests in the phase that implements it.

