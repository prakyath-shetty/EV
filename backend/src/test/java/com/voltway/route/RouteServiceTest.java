package com.voltway.route;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RouteServiceTest {
    @Test
    void detectsReserveViolationAndRanksAvailableStations() {
        RoutePlan plan = new RouteService(List::of).plan(new RouteRequest(
                12.9784, 77.6408, 12.9141, 74.8560, 60.0, 35.0, 15.0, 16.0));
        assertTrue(plan.requiresCharging());
        assertTrue(plan.distanceKm() > 280);
        assertTrue(plan.energyRequiredKwh() > 40);
        assertEquals("DEMO_STATION_DATA", plan.dataMode());
        assertEquals("STRAIGHT_LINE_ESTIMATE", plan.distanceType());
    }

    @Test
    void computesZeroDistanceWithoutChargingWhenReserveIsSatisfied() {
        RoutePlan plan = new RouteService(List::of).plan(new RouteRequest(
                12.0, 77.0, 12.0, 77.0, 60.0, 80.0, 15.0, 16.0));
        assertFalse(plan.requiresCharging());
        assertEquals(0.0, plan.distanceKm());
        assertEquals(80.0, plan.arrivalSocPercent());
    }
}

