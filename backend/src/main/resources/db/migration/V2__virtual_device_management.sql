ALTER TABLE chargers ALTER COLUMN station_id DROP NOT NULL;
ALTER TABLE chargers ADD COLUMN device_identifier VARCHAR(120) NOT NULL DEFAULT 'virtual-unassigned';
ALTER TABLE chargers ADD COLUMN health_score INTEGER NOT NULL DEFAULT 100 CHECK (health_score BETWEEN 0 AND 100);
ALTER TABLE chargers ADD COLUMN simulated BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE chargers ADD COLUMN integration_profile_id UUID;

CREATE TABLE integration_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL,
    integration_type VARCHAR(40) NOT NULL,
    provider VARCHAR(100) NOT NULL,
    configuration JSONB NOT NULL DEFAULT '{}'::jsonb,
    enabled BOOLEAN NOT NULL DEFAULT FALSE,
    operational_status VARCHAR(40) NOT NULL DEFAULT 'CONFIGURED_NOT_CONNECTED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
ALTER TABLE chargers ADD CONSTRAINT fk_charger_integration_profile FOREIGN KEY (integration_profile_id) REFERENCES integration_profiles(id);
CREATE UNIQUE INDEX idx_charger_device_identifier ON chargers(device_identifier);

CREATE TABLE device_activity_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    charger_id UUID NOT NULL REFERENCES chargers(id),
    event_type VARCHAR(60) NOT NULL,
    detail VARCHAR(500) NOT NULL,
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_device_logs_charger_time ON device_activity_logs(charger_id, occurred_at DESC);

