package com.voltway.booking;

import com.voltway.station.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.temporal.ChronoUnit;
import java.time.Instant; import java.util.*;

@Service
public class BookingService {
    private final BookingRepository bookings; private final ChargerRepository chargers; private final BookingIdempotencyGuardRepository idempotencyGuards;
    public BookingService(BookingRepository bookings, ChargerRepository chargers,BookingIdempotencyGuardRepository idempotencyGuards){this.bookings=bookings;this.chargers=chargers;this.idempotencyGuards=idempotencyGuards;}
    @Transactional
    public Booking create(UUID chargerId, String email, Instant start, Instant end, String key) {
        start=start.truncatedTo(ChronoUnit.MICROS);
        end=end.truncatedTo(ChronoUnit.MICROS);
        if (!end.isAfter(start)) throw new IllegalArgumentException("end must be after start");
        idempotencyGuards.acquire(key);
        var existing = bookings.findByIdempotencyKey(key);
        if (existing.isPresent()) {
            var booking=existing.get();
            if(!booking.getCustomerEmail().equalsIgnoreCase(email) || !booking.getCharger().getId().equals(chargerId) || !booking.getStartsAt().equals(start) || !booking.getEndsAt().equals(end))
                throw new IllegalStateException("idempotency key was already used for a different booking");
            return booking;
        }
        if (start.isBefore(Instant.now())) throw new IllegalArgumentException("booking must start in the future");
        var charger = chargers.findForUpdate(chargerId).orElseThrow(() -> new NoSuchElementException("charger not found"));
        if (charger.getStatus() != ChargerStatus.AVAILABLE) throw new IllegalStateException("charger is not available");
        if (bookings.existsByChargerIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThan(chargerId, BookingStatus.CONFIRMED, end, start))
            throw new IllegalStateException("charger is already reserved for the requested interval");
        return bookings.save(new Booking(charger, email, start, end, key));
    }
    @Transactional public void cancel(UUID id,String email) {
        var visible=bookings.findByIdAndCustomerEmail(id,email).orElseThrow(()->new NoSuchElementException("booking not found"));
        chargers.findForUpdate(visible.getCharger().getId()).orElseThrow(()->new NoSuchElementException("charger not found"));
        var locked=bookings.findForUpdateByIdAndCustomerEmail(id,email).orElseThrow(()->new NoSuchElementException("booking not found"));
        locked.cancel();
    }
    public List<Booking> byCustomer(String email){return bookings.findByCustomerEmailOrderByStartsAtDesc(email);}
}

