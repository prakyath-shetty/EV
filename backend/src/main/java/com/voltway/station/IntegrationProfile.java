package com.voltway.station;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="integration_profiles")
public class IntegrationProfile {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(nullable=false) private String name;
    @Enumerated(EnumType.STRING) @Column(name="integration_type",nullable=false) private IntegrationType integrationType;
    @Column(nullable=false) private String provider;
    @Column(columnDefinition="jsonb",nullable=false) private String configuration="{}";
    @Column(nullable=false) private boolean enabled;
    @Column(name="operational_status",nullable=false) private String operationalStatus="CONFIGURED_NOT_CONNECTED";
    @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
    protected IntegrationProfile() {}
    public IntegrationProfile(String name, IntegrationType type, String provider, String configuration, boolean enabled){this.name=name;this.integrationType=type;this.provider=provider;this.configuration=configuration;this.enabled=enabled;}
    public UUID getId(){return id;} public String getName(){return name;} public IntegrationType getIntegrationType(){return integrationType;} public String getProvider(){return provider;} public String getConfiguration(){return configuration;} public boolean isEnabled(){return enabled;} public String getOperationalStatus(){return operationalStatus;}
}
