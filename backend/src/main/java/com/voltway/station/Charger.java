package com.voltway.station;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity @Table(name="chargers")
public class Charger {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="station_id") private Station station;
    @Column(name="connector_type", nullable=false) private String connectorType;
    @Column(name="max_power_kw", nullable=false, precision=8, scale=2) private BigDecimal maxPowerKw;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ChargerStatus status;
    @Column(name="device_identifier", nullable=false, unique=true) private String deviceIdentifier;
    @Column(name="health_score", nullable=false) private int healthScore = 100;
    @Column(nullable=false) private boolean simulated = true;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="integration_profile_id") private IntegrationProfile integrationProfile;
    @Version private long version;
    protected Charger() {}
    public Charger(Station station, String connectorType, double maxPowerKw, ChargerStatus status) {
        this.station=station; this.connectorType=connectorType; this.maxPowerKw=BigDecimal.valueOf(maxPowerKw); this.status=status;
        this.deviceIdentifier="virtual-"+UUID.randomUUID();
    }
    public void configure(String connector, BigDecimal power, ChargerStatus nextStatus) { connectorType=connector; maxPowerKw=power; status=nextStatus; }
    public void assign(Station nextStation) { station=nextStation; }
    public void setIntegrationProfile(IntegrationProfile profile) { integrationProfile=profile; }
    public void setDeviceIdentifierForRegistration(String identifier) { deviceIdentifier=identifier; }
    public void updateHealth(int score) { healthScore=score; }
    public UUID getId(){return id;} public Station getStation(){return station;} public String getConnectorType(){return connectorType;}
    public BigDecimal getMaxPowerKw(){return maxPowerKw;} public ChargerStatus getStatus(){return status;} public String getDeviceIdentifier(){return deviceIdentifier;} public int getHealthScore(){return healthScore;} public boolean isSimulated(){return simulated;} public IntegrationProfile getIntegrationProfile(){return integrationProfile;}
}

