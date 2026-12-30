package com.voltway.booking;

import com.voltway.station.Charger;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="bookings", indexes=@Index(name="idx_booking_resource_time", columnList="charger_id,starts_at,ends_at"))
public class Booking {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="charger_id") private Charger charger;
    @Column(name="customer_email", nullable=false) private String customerEmail;
    @Column(name="starts_at", nullable=false) private Instant startsAt;
    @Column(name="ends_at", nullable=false) private Instant endsAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private BookingStatus status;
    @Column(name="idempotency_key", nullable=false, unique=true) private String idempotencyKey;
    @Column(name="created_at", nullable=false) private Instant createdAt=Instant.now();
    protected Booking() {}
    public Booking(Charger charger, String email, Instant startsAt, Instant endsAt, String key) {
        this.charger=charger; this.customerEmail=email; this.startsAt=startsAt; this.endsAt=endsAt; this.status=BookingStatus.CONFIRMED; this.idempotencyKey=key;
    }
    public void cancel() { if(status!=BookingStatus.CONFIRMED) throw new IllegalStateException("booking is not active"); status=BookingStatus.CANCELLED; }
    public UUID getId(){return id;} public Charger getCharger(){return charger;} public String getCustomerEmail(){return customerEmail;}
    public Instant getStartsAt(){return startsAt;} public Instant getEndsAt(){return endsAt;} public BookingStatus getStatus(){return status;} public String getIdempotencyKey(){return idempotencyKey;}
}

