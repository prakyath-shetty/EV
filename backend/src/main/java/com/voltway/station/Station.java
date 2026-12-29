package com.voltway.station;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "stations")
public class Station {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable=false) private String name;
    @Column(nullable=false) private String address;
    @Column(nullable=false, precision=9, scale=6) private BigDecimal latitude;
    @Column(nullable=false, precision=9, scale=6) private BigDecimal longitude;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private StationStatus status;
    @Column(name="price_per_kwh", nullable=false, precision=10, scale=4) private BigDecimal pricePerKwh;
    @Column(name="opening_hours", nullable=false) private String openingHours;
    @Column(name="demo_data", nullable=false) private boolean demoData;
    @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();
    protected Station() {}
    public Station(String name, String address, double latitude, double longitude, StationStatus status, double price, boolean demoData) {
        this.name=name; this.address=address; this.latitude=BigDecimal.valueOf(latitude); this.longitude=BigDecimal.valueOf(longitude);
        this.status=status; this.pricePerKwh=BigDecimal.valueOf(price); this.openingHours="24/7"; this.demoData=demoData;
    }
    public UUID getId(){return id;} public String getName(){return name;} public String getAddress(){return address;}
    public BigDecimal getLatitude(){return latitude;} public BigDecimal getLongitude(){return longitude;} public StationStatus getStatus(){return status;}
    public BigDecimal getPricePerKwh(){return pricePerKwh;} public String getOpeningHours(){return openingHours;} public boolean isDemoData(){return demoData;}
}

