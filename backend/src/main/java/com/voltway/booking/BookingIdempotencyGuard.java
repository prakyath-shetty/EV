package com.voltway.booking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name="booking_idempotency_guards")
public class BookingIdempotencyGuard {
    @Id
    @Column(name="idempotency_key", length=120)
    private String idempotencyKey;

    @Column(name="created_at", nullable=false)
    private Instant createdAt=Instant.now();

    protected BookingIdempotencyGuard() {}
    public BookingIdempotencyGuard(String idempotencyKey) { this.idempotencyKey=idempotencyKey; }
}
