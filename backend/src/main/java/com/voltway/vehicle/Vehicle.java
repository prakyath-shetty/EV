package com.voltway.vehicle;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="vehicles",indexes=@Index(name="idx_vehicles_owner",columnList="owner_email"))
public class Vehicle {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(name="owner_email",nullable=false) private String ownerEmail;
    @Column(nullable=false) private String manufacturer;
    @Column(nullable=false) private String model;
    private String nickname;
    @Column(name="registration_label") private String registrationLabel;
    @Column(name="model_year",nullable=false) private int modelYear;
    @Column(name="battery_capacity_kwh",nullable=false,precision=8,scale=2) private BigDecimal batteryCapacityKwh;
    @Column(name="max_charging_power_kw",nullable=false,precision=8,scale=2) private BigDecimal maxChargingPowerKw;
    @Column(name="max_ac_charging_power_kw",nullable=false,precision=8,scale=2) private BigDecimal maxAcChargingPowerKw=BigDecimal.valueOf(7.2);
    @Column(name="max_dc_charging_power_kw",nullable=false,precision=8,scale=2) private BigDecimal maxDcChargingPowerKw=BigDecimal.valueOf(50);
    @Column(name="current_battery_percent",nullable=false,precision=5,scale=2) private BigDecimal currentBatteryPercent=BigDecimal.valueOf(80);
    @Column(name="connector_type",nullable=false) private String connectorType;
    @Column(name="estimated_range_km",nullable=false,precision=8,scale=2) private BigDecimal estimatedRangeKm;
    @Column(name="consumption_kwh_per_100km",nullable=false,precision=8,scale=2) private BigDecimal consumptionKwhPer100km;
    @Column(name="demonstration_specification",nullable=false) private boolean demonstrationSpecification=true;
    @Column(nullable=false) private boolean favourite=false;
    @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
    @Column(name="updated_at",nullable=false) private Instant updatedAt=Instant.now();
    protected Vehicle() {}
    public Vehicle(String owner,String make,String model,int year,BigDecimal battery,BigDecimal power,String connector,BigDecimal range,BigDecimal consumption){ownerEmail=owner;manufacturer=make;this.model=model;modelYear=year;batteryCapacityKwh=battery;maxChargingPowerKw=power;connectorType=connector;estimatedRangeKm=range;consumptionKwhPer100km=consumption;}
    public void update(String make,String model,int year,BigDecimal battery,BigDecimal power,String connector,BigDecimal range,BigDecimal consumption,boolean favourite){manufacturer=make;this.model=model;modelYear=year;batteryCapacityKwh=battery;maxChargingPowerKw=power;connectorType=connector;estimatedRangeKm=range;consumptionKwhPer100km=consumption;this.favourite=favourite;updatedAt=Instant.now();}
    public void updateGarageDetails(String nickname,String registration,BigDecimal soc,BigDecimal acPower,BigDecimal dcPower){this.nickname=nickname;registrationLabel=registration;currentBatteryPercent=soc;maxAcChargingPowerKw=acPower;maxDcChargingPowerKw=dcPower;updatedAt=Instant.now();}
    public UUID getId(){return id;} public String getOwnerEmail(){return ownerEmail;} public String getManufacturer(){return manufacturer;} public String getModel(){return model;} public String getNickname(){return nickname;} public String getRegistrationLabel(){return registrationLabel;} public int getModelYear(){return modelYear;} public BigDecimal getBatteryCapacityKwh(){return batteryCapacityKwh;} public BigDecimal getMaxChargingPowerKw(){return maxChargingPowerKw;} public BigDecimal getMaxAcChargingPowerKw(){return maxAcChargingPowerKw;} public BigDecimal getMaxDcChargingPowerKw(){return maxDcChargingPowerKw;} public BigDecimal getCurrentBatteryPercent(){return currentBatteryPercent;} public String getConnectorType(){return connectorType;} public BigDecimal getEstimatedRangeKm(){return estimatedRangeKm;} public BigDecimal getConsumptionKwhPer100km(){return consumptionKwhPer100km;} public boolean isDemonstrationSpecification(){return demonstrationSpecification;} public boolean isFavourite(){return favourite;}
}
