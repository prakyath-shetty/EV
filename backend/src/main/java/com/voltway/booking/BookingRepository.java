package com.voltway.booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant; import java.util.*;
public interface BookingRepository extends JpaRepository<Booking, UUID> {
    Optional<Booking> findByIdempotencyKey(String key);
    boolean existsByChargerIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThan(UUID chargerId, BookingStatus status, Instant end, Instant start);
    List<Booking> findByCustomerEmailOrderByStartsAtDesc(String email);
}

