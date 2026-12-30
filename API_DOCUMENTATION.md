# VOLTWAY API Reference

Base URL: `/api/v1`.

## Authentication

- `POST /auth/register` accepts email/password (12–128 characters) and creates a persistent CUSTOMER account.
- `POST /auth/login` issues a 15-minute HS256 access token and a 30-day opaque refresh token.
- `POST /auth/refresh` rotates and revokes the previous refresh token.
- `POST /auth/logout` revokes the supplied refresh token.

Send `Authorization: Bearer <accessToken>` to protected APIs. Configure `JWT_SECRET` with at least 32 random bytes outside local development; non-local profiles reject the development default. Refresh tokens are stored as SHA-256 hashes. Production still needs rate limiting, account recovery, email verification, secure refresh-token cookie handling, and operational secret management.

## `GET /stations`

Returns station cards with coordinates, status, tariff, charger count, and a `demoData` flag. It is public in the local baseline so the console can display the network without credentials.

## `POST /routes/plan`

Request:

```json
{"originLat":12.9784,"originLon":77.6408,"destinationLat":12.9141,"destinationLon":74.856,"batteryKwh":60,"socPercent":35,"reservePercent":15,"consumptionKwhPer100Km":16}
```

The response includes route distance, drive minutes, energy requirement, arrival state of charge, estimated cost, charging requirement, explainable stops, and `dataMode`. The current route geometry and traffic are not provider-backed. `distanceType` is `STRAIGHT_LINE_ESTIMATE`; it is not road distance or a navigable route. Use a configured routing provider before presenting road distance, drive time, or turn-by-turn guidance as provider-backed.

## `GET /vehicles`, `POST /vehicles`, `PUT /vehicles/{id}`, `DELETE /vehicles/{id}`

Vehicle garage endpoints require authentication. Ownership is derived from the authenticated account name; a caller cannot select another owner's email in the request. Vehicle specification values supplied by the customer are user-entered estimates and are not manufacturer-verified. Fields include manufacturer/model/year, battery capacity, charge power, connector, estimated range, consumption, and favourite status.
The garage DTO also accepts `nickname`, `registrationLabel`, `currentBatteryPercent`, `maxAcChargingPowerKw`, and `maxDcChargingPowerKw`; defaults are stored by migration V4 for existing rows.

## `POST /bookings`

Requires Bearer authentication. Request fields: `chargerId`, `startsAt`, `endsAt`, and a client-generated `idempotencyKey`; customer identity is always derived from the access token. The endpoint returns `409` for invalid/overlapping reservations, past start times, or a reused key whose booking details differ, and `404` for an unknown charger. Repeating the same request with the same key returns the original reservation. It never trusts a client-provided price or availability value.

## `GET /bookings`

Requires Bearer authentication and returns only the signed-in account's bookings. No email query parameter is accepted.

## `DELETE /bookings/{id}`

Requires Bearer authentication. Only the booking owner can cancel it; cancellation changes status to `CANCELLED` and retains the record for history. Unknown and other-account booking IDs both return `404`.

## `GET /stations`

Each station includes `chargerOptions` with virtual charger IDs, connector types, power and status. Seeded records are marked `demoData`; demo reservations are database-backed software reservations and do not trigger charging hardware.

OpenAPI UI is generated at `/swagger-ui.html` when the backend is running.

## Virtual device management (authenticated)

- `GET /virtual-devices` lists software-managed charger records and their assignment/configuration.
- `POST /virtual-devices` registers a virtual charger (`identifier`, `connectorType`, `powerKw`).
- `PUT /virtual-devices/{id}/assignment?stationId=...` assigns a charger; `DELETE` on the same route unassigns it.
- `PUT /virtual-devices/{id}/configuration` changes connector, power, and operational status.
- `POST /virtual-devices/integration-profiles` saves an adapter profile; `GET` lists profiles.
- `PUT /virtual-devices/{id}/integration-profile/{profileId}` assigns a profile.
- `GET /virtual-devices/{id}/activity` returns activity history.

All registered devices are virtual. Saving or assigning an OCPP, telemetry, smart-meter, energy, payment, maps, routing, email, AI, or weather profile does not initiate a connection. `operationalStatus` remains `CONFIGURED_NOT_CONNECTED` until a separately implemented adapter is explicitly enabled and verified against its service.

