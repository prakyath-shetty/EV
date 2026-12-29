CREATE TABLE vehicles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_email VARCHAR(255) NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    model VARCHAR(120) NOT NULL,
    model_year INTEGER NOT NULL CHECK (model_year BETWEEN 1990 AND 2100),
    battery_capacity_kwh NUMERIC(8,2) NOT NULL CHECK (battery_capacity_kwh > 0),
    max_charging_power_kw NUMERIC(8,2) NOT NULL CHECK (max_charging_power_kw > 0),
    connector_type VARCHAR(40) NOT NULL,
    estimated_range_km NUMERIC(8,2) NOT NULL CHECK (estimated_range_km > 0),
    consumption_kwh_per_100km NUMERIC(8,2) NOT NULL CHECK (consumption_kwh_per_100km > 0),
    demonstration_specification BOOLEAN NOT NULL DEFAULT TRUE,
    favourite BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_vehicles_owner ON vehicles(owner_email);

