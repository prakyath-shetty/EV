ALTER TABLE vehicles ADD COLUMN nickname VARCHAR(80);
ALTER TABLE vehicles ADD COLUMN registration_label VARCHAR(40);
ALTER TABLE vehicles ADD COLUMN current_battery_percent NUMERIC(5,2) NOT NULL DEFAULT 80 CHECK (current_battery_percent BETWEEN 0 AND 100);
ALTER TABLE vehicles ADD COLUMN max_ac_charging_power_kw NUMERIC(8,2) NOT NULL DEFAULT 7.20 CHECK (max_ac_charging_power_kw > 0);
ALTER TABLE vehicles ADD COLUMN max_dc_charging_power_kw NUMERIC(8,2) NOT NULL DEFAULT 50.00 CHECK (max_dc_charging_power_kw > 0);
