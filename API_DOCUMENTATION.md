# VOLTWAY API Reference

Base URL: `/api/v1`.

## `GET /stations`

Returns station cards with coordinates, status, tariff, charger count, and a `demoData` flag. It is public in the local baseline so the console can display the network without credentials.

## `POST /routes/plan`

Request:

```json
{"originLat":12.9784,"originLon":77.6408,"destinationLat":12.9141,"destinationLon":74.856,"batteryKwh":60,"socPercent":35,"reservePercent":15,"consumptionKwhPer100Km":16}
```

The response includes route distance, drive minutes, energy requirement, arrival state of charge, estimated cost, charging requirement, explainable stops, and `dataMode`. The current route geometry and traffic are not provider-backed.

## `POST /bookings`

Request fields: `chargerId`, `customerEmail`, `startsAt`, `endsAt`, and a client-generated `idempotencyKey`. The endpoint returns `409` on invalid/overlapping reservations and `404` for an unknown charger. It never trusts a client-provided price or availability value.

## `GET /bookings?email=...`

Returns bookings for a customer. This endpoint is intentionally protected in the local API with HTTP Basic authentication; production must use the planned JWT/refresh-token flow and resource ownership checks.

## `DELETE /bookings/{id}`

Cancels/removes a booking in the baseline. Production should retain an immutable cancellation event and enforce owner/admin authorization.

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

