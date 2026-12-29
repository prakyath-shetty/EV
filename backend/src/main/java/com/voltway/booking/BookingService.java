package com.voltway.booking;

import com.voltway.station.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.Instant; import java.util.*;

@Service
public class BookingService {
    private final BookingRepository bookings; private final ChargerRepository chargers;
    public BookingService(BookingRepository bookings, ChargerRepository chargers){this.bookings=bookings;this.chargers=chargers;}
    @Transactional
    public Booking create(UUID chargerId, String email, Instant start, Instant end, String key) {
        if (!end.isAfter(start)) throw new IllegalArgumentException("end must be after start");
        var existing = bookings.findByIdempotencyKey(key); if (existing.isPresent()) return existing.get();
        var charger = chargers.findForUpdate(chargerId).orElseThrow(() -> new NoSuchElementException("charger not found"));
        if (charger.getStatus() != ChargerStatus.AVAILABLE) throw new IllegalStateException("charger is not available");
        if (bookings.existsByChargerIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThan(chargerId, BookingStatus.CONFIRMED, end, start))
            throw new IllegalStateException("charger is already reserved for the requested interval");
        return bookings.save(new Booking(charger, email, start, end, key));
    }
    @Transactional public void cancel(UUID id) { var b=bookings.findById(id).orElseThrow(); bookings.delete(b); }
    public List<Booking> byCustomer(String email){return bookings.findByCustomerEmailOrderByStartsAtDesc(email);}
}

