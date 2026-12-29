package com.voltway.route;
import java.util.List;
public record RoutePlan(double distanceKm, double driveMinutes, double energyRequiredKwh, double arrivalSocPercent,
                        double estimatedCost, boolean requiresCharging, List<Stop> recommendedStops, String dataMode, String distanceType) {
    public record Stop(String stationName, double distanceFromOriginKm, double pricePerKwh, String reason) {}
}

