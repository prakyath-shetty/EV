package com.voltway.station;
import jakarta.transaction.Transactional; import org.springframework.stereotype.Service; import java.math.BigDecimal; import java.util.*;
@Service public class VirtualDeviceService {
    private final ChargerRepository chargers; private final StationRepository stations; private final IntegrationProfileRepository profiles; private final DeviceActivityRepository logs;
    public VirtualDeviceService(ChargerRepository c,StationRepository s,IntegrationProfileRepository p,DeviceActivityRepository l){chargers=c;stations=s;profiles=p;logs=l;}
    @Transactional public Charger register(String identifier,String connector,BigDecimal power){if(chargers.findAll().stream().anyMatch(c->c.getDeviceIdentifier().equals(identifier)))throw new IllegalArgumentException("device identifier already exists");var c=chargers.save(new Charger(null,connector,power.doubleValue(),ChargerStatus.AVAILABLE)); c.setDeviceIdentifierForRegistration(identifier); logs.save(new DeviceActivityLog(c,"REGISTERED","Virtual charger registered; no physical device connection was attempted.")); return c;}
    @Transactional public Charger assign(UUID id,UUID stationId){var c=charger(id);var station=stations.findById(stationId).orElseThrow(()->new NoSuchElementException("station not found"));c.assign(station);logs.save(new DeviceActivityLog(c,"ASSIGNED","Assigned to station "+station.getName()));return c;}
    @Transactional public Charger unassign(UUID id){var c=charger(id);c.assign(null);logs.save(new DeviceActivityLog(c,"UNASSIGNED","Removed from station assignment."));return c;}
    @Transactional public Charger configure(UUID id,String connector,BigDecimal power,ChargerStatus status){var c=charger(id);c.configure(connector,power,status);logs.save(new DeviceActivityLog(c,"CONFIGURED","Virtual configuration updated: "+connector+", "+power+" kW, "+status));return c;}
    @Transactional public Charger profile(UUID id,UUID profileId){var c=charger(id);var p=profiles.findById(profileId).orElseThrow(()->new NoSuchElementException("integration profile not found"));c.setIntegrationProfile(p);logs.save(new DeviceActivityLog(c,"PROFILE_ASSIGNED","Profile "+p.getName()+" assigned; operational connectivity is not asserted."));return c;}
    public List<Charger> all(){return chargers.findAll();} public List<DeviceActivityLog> activity(UUID id){charger(id);return logs.findTop100ByChargerIdOrderByOccurredAtDesc(id);}
    private Charger charger(UUID id){return chargers.findById(id).orElseThrow(()->new NoSuchElementException("virtual charger not found"));}
}
