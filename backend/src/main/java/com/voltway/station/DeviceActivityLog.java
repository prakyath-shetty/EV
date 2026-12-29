package com.voltway.station;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="device_activity_logs")
public class DeviceActivityLog {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="charger_id") private Charger charger;
    @Column(name="event_type",nullable=false) private String eventType;
    @Column(nullable=false) private String detail;
    @Column(nullable=false) private boolean simulated=true;
    @Column(name="occurred_at",nullable=false) private Instant occurredAt=Instant.now();
    protected DeviceActivityLog() {}
    public DeviceActivityLog(Charger charger,String eventType,String detail){this.charger=charger;this.eventType=eventType;this.detail=detail;}
    public UUID getId(){return id;} public String getEventType(){return eventType;} public String getDetail(){return detail;} public Instant getOccurredAt(){return occurredAt;} public boolean isSimulated(){return simulated;}
}
