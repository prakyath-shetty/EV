CREATE INDEX idx_booking_customer_status ON bookings(customer_email, status, starts_at DESC);
