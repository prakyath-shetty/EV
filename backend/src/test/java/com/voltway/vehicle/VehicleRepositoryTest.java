package com.voltway.vehicle;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties={"spring.flyway.enabled=false","spring.jpa.hibernate.ddl-auto=create-drop"})
class VehicleRepositoryTest {
    @Autowired VehicleRepository vehicles;
    private Vehicle vehicle(String owner,String model){return new Vehicle(owner,"Demo Motors",model,2025,BigDecimal.valueOf(60),BigDecimal.valueOf(100),"CCS2",BigDecimal.valueOf(400),BigDecimal.valueOf(16));}

    @Test void persistsListsUpdatesAndDeletesVehicle() {
        var saved=vehicles.saveAndFlush(vehicle("a@voltway.local","Tourer"));
        assertEquals(1,vehicles.findByOwnerEmailOrderByCreatedAtDesc("a@voltway.local").size());
        saved.update("Demo Motors","Tourer Plus",2026,BigDecimal.valueOf(72),BigDecimal.valueOf(120),"CCS2",BigDecimal.valueOf(450),BigDecimal.valueOf(15),true);
        vehicles.saveAndFlush(saved);
        assertEquals("Tourer Plus",vehicles.findByIdAndOwnerEmail(saved.getId(),"a@voltway.local").orElseThrow().getModel());
        vehicles.delete(vehicles.findByIdAndOwnerEmail(saved.getId(),"a@voltway.local").orElseThrow());
        assertTrue(vehicles.findByOwnerEmailOrderByCreatedAtDesc("a@voltway.local").isEmpty());
    }

    @Test void ownershipQueriesDoNotExposeAnotherOwnersVehicle() {
        var saved=vehicles.saveAndFlush(vehicle("owner@voltway.local","Private EV"));
        assertTrue(vehicles.findByIdAndOwnerEmail(saved.getId(),"other@voltway.local").isEmpty());
        assertTrue(vehicles.findByOwnerEmailOrderByCreatedAtDesc("other@voltway.local").isEmpty());
    }

}
