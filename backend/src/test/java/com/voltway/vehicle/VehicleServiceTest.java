package com.voltway.vehicle;

import org.junit.jupiter.api.Test;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class VehicleServiceTest {
    @Test void supportsCreateListUpdateDeleteAndOwnerIsolation() {
        var records=new HashMap<UUID,Vehicle>();
        VehicleRepository repository=(VehicleRepository)Proxy.newProxyInstance(VehicleRepository.class.getClassLoader(),new Class<?>[]{VehicleRepository.class},(proxy,method,args)->{
            return switch(method.getName()) {
                case "save" -> {var v=(Vehicle)args[0];if(v.getId()==null){var id=UUID.randomUUID();var f=Vehicle.class.getDeclaredField("id");f.setAccessible(true);f.set(v,id);}records.put(v.getId(),v);yield v;}
                case "findByOwnerEmailOrderByCreatedAtDesc" -> records.values().stream().filter(v->v.getOwnerEmail().equals(args[0])).toList();
                case "findByIdAndOwnerEmail" -> Optional.ofNullable(records.get(args[0])).filter(v->v.getOwnerEmail().equals(args[1]));
                case "delete" -> {records.remove(((Vehicle)args[0]).getId());yield null;}
                case "toString" -> "InMemoryVehicleRepository";
                default -> throw new UnsupportedOperationException(method.getName());
            };
        });
        var service=new VehicleService(repository);
        var v=service.create("owner@voltway.local","Demo","Tourer",2025,BigDecimal.valueOf(60),BigDecimal.valueOf(100),"CCS2",BigDecimal.valueOf(400),BigDecimal.valueOf(16),"My EV","EV-1",BigDecimal.valueOf(75),BigDecimal.valueOf(11),BigDecimal.valueOf(100));
        assertEquals(1,service.list("owner@voltway.local").size());
        assertTrue(service.list("other@voltway.local").isEmpty());
        assertThrows(NoSuchElementException.class,()->service.update("other@voltway.local",v.getId(),"Demo","Changed",2025,BigDecimal.valueOf(60),BigDecimal.valueOf(100),"CCS2",BigDecimal.valueOf(400),BigDecimal.valueOf(16),false,"","",BigDecimal.valueOf(50),BigDecimal.valueOf(11),BigDecimal.valueOf(100)));
        var updated=service.update("owner@voltway.local",v.getId(),"Demo","Tourer X",2026,BigDecimal.valueOf(70),BigDecimal.valueOf(120),"CCS2",BigDecimal.valueOf(450),BigDecimal.valueOf(15),true,"My EV","EV-1",BigDecimal.valueOf(60),BigDecimal.valueOf(11),BigDecimal.valueOf(120));
        assertEquals("Tourer X",updated.getModel());
        assertThrows(NoSuchElementException.class,()->service.delete("other@voltway.local",v.getId()));
        service.delete("owner@voltway.local",v.getId());
        assertTrue(service.list("owner@voltway.local").isEmpty());
    }
}
