package com.voltway.api;
import com.voltway.station.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/v1/stations")
public class StationController {
    private final StationRepository stations; private final ChargerRepository chargers;
    public StationController(StationRepository stations, ChargerRepository chargers){this.stations=stations;this.chargers=chargers;}
    @GetMapping public List<Map<String,Object>> list(){return stations.findAll().stream().map(s -> {var stationChargers=chargers.findByStationId(s.getId());var options=stationChargers.stream().map(c->Map.<String,Object>of("id",c.getId(),"connectorType",c.getConnectorType(),"powerKw",c.getMaxPowerKw(),"status",c.getStatus())).toList();return Map.<String,Object>of("id",s.getId(),"name",s.getName(),"address",s.getAddress(),"latitude",s.getLatitude(),"longitude",s.getLongitude(),"status",s.getStatus(),"pricePerKwh",s.getPricePerKwh(),"demoData",s.isDemoData(),"chargers",stationChargers.size(),"chargerOptions",options);}).toList();}
}

