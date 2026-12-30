package com.voltway.route;

import com.voltway.station.*; import org.springframework.stereotype.Service;
import java.util.*;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class RouteService {
    private final Supplier<List<Station>> stationSource;
    @Autowired public RouteService(StationRepository stations){this(stations::findAll);}
    public RouteService(Supplier<List<Station>> stationSource){this.stationSource=stationSource;}
    public RoutePlan plan(RouteRequest r) {
        double d = haversine(r.originLat(),r.originLon(),r.destinationLat(),r.destinationLon());
        double energy = d * r.consumptionKwhPer100Km() / 100.0;
        double available = r.batteryKwh() * r.socPercent()/100.0;
        double reserve = r.batteryKwh() * r.reservePercent()/100.0;
        double arrival = Math.max(0, (available-energy)/r.batteryKwh()*100.0);
        boolean needs = available-energy < reserve;
        var stops = stationSource.get().stream().filter(s -> s.getStatus()!=StationStatus.OFFLINE)
            .sorted(Comparator.comparingDouble(s -> distanceToLine(r, s.getLatitude().doubleValue(), s.getLongitude().doubleValue())))
            .limit(needs ? 3 : 1)
            .map(s -> new RoutePlan.Stop(s.getName(), haversine(r.originLat(),r.originLon(),s.getLatitude().doubleValue(),s.getLongitude().doubleValue()),
                    s.getPricePerKwh().doubleValue(), "Ranked by route proximity, availability and price; provider traffic is not enabled."))
            .toList();
        double cost = energy * (stops.isEmpty()?0.24:stops.getFirst().pricePerKwh());
        return new RoutePlan(round(d), round(d/72*60), round(energy), round(arrival), round(cost), needs, stops, "DEMO_STATION_DATA", "STRAIGHT_LINE_ESTIMATE");
    }
    private static double distanceToLine(RouteRequest r,double lat,double lon){return Math.abs(haversine(r.originLat(),r.originLon(),lat,lon)+haversine(lat,lon,r.destinationLat(),r.destinationLon())-haversine(r.originLat(),r.originLon(),r.destinationLat(),r.destinationLon()));}
    static double haversine(double a,double b,double c,double d){double p=Math.PI/180, x=(c-a)*p,y=(d-b)*p; return 6371*2*Math.asin(Math.sqrt(Math.sin(x/2)*Math.sin(x/2)+Math.cos(a*p)*Math.cos(c*p)*Math.sin(y/2)*Math.sin(y/2)));}
    private static double round(double v){return Math.round(v*100.0)/100.0;}
}

