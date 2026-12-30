package com.voltway.booking;

import com.voltway.station.*;
import org.junit.jupiter.api.Test;
import java.lang.reflect.*;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {
    @Test void bookingRetriesAreIdempotentAndOwnerScopedCancellationIsRetained() throws Exception {
        UUID chargerId=UUID.randomUUID();
        Charger charger=new Charger(null,"CCS2",120,ChargerStatus.AVAILABLE);
        setId(charger,chargerId);
        var records=new ArrayList<Booking>();
        BookingRepository bookings=(BookingRepository)Proxy.newProxyInstance(getClass().getClassLoader(),new Class<?>[]{BookingRepository.class},(proxy,method,args)->switch(method.getName()){
            case "findByIdempotencyKey" -> records.stream().filter(b->b.getIdempotencyKey().equals(args[0])).findFirst();
            case "existsByChargerIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThan" -> records.stream().anyMatch(b->b.getCharger().getId().equals(args[0])&&b.getStatus()==args[1]&&b.getStartsAt().isBefore((Instant)args[2])&&b.getEndsAt().isAfter((Instant)args[3]));
            case "save" -> {Booking b=(Booking)args[0];setId(b,UUID.randomUUID());records.add(b);yield b;}
            case "findByIdAndCustomerEmail", "findForUpdateByIdAndCustomerEmail" -> records.stream().filter(b->b.getId().equals(args[0])&&b.getCustomerEmail().equals(args[1])).findFirst();
            case "findByCustomerEmailOrderByStartsAtDesc" -> records.stream().filter(b->b.getCustomerEmail().equals(args[0])).toList();
            default -> throw new UnsupportedOperationException(method.getName());
        });
        ChargerRepository chargers=(ChargerRepository)Proxy.newProxyInstance(getClass().getClassLoader(),new Class<?>[]{ChargerRepository.class},(proxy,method,args)->method.getName().equals("findForUpdate")?Optional.of(charger):throwUnsupported(method));
        BookingIdempotencyGuardRepository guards=(BookingIdempotencyGuardRepository)Proxy.newProxyInstance(getClass().getClassLoader(),new Class<?>[]{BookingIdempotencyGuardRepository.class},(proxy,method,args)->method.getName().equals("acquire")?null:throwUnsupported(method));
        var service=new BookingService(bookings,chargers,guards);
        var start=Instant.now().plusSeconds(86_400);var end=start.plusSeconds(3600);
        Booking created=service.create(chargerId,"owner@example.com",start,end,"request-1");
        assertSame(created,service.create(chargerId,"owner@example.com",start,end,"request-1"));
        assertThrows(IllegalStateException.class,()->service.create(chargerId,"other@example.com",start,end,"request-1"));
        assertThrows(IllegalStateException.class,()->service.create(chargerId,"owner@example.com",start.plusSeconds(1800),end,"request-2"));
        assertThrows(NoSuchElementException.class,()->service.cancel(created.getId(),"other@example.com"));
        service.cancel(created.getId(),"owner@example.com");
        assertEquals(BookingStatus.CANCELLED,created.getStatus());
        assertEquals(1,service.byCustomer("owner@example.com").size());
    }

    private static Object throwUnsupported(Method method){throw new UnsupportedOperationException(method.getName());}
    private static void setId(Object entity,UUID id)throws Exception{Field f=entity.getClass().getDeclaredField("id");f.setAccessible(true);f.set(entity,id);}
}
