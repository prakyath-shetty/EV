CREATE TABLE booking_idempotency_guards (
    idempotency_key VARCHAR(120) PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
