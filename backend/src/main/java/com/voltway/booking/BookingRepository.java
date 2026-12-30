package com.voltway.booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant; import java.util.*;
public interface BookingRepository extends JpaRepository<Booking, UUID> {
    Optional<Booking> findByIdempotencyKey(String key);
    Optional<Booking> findByIdAndCustomerEmail(UUID id, String customerEmail);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select b from Booking b where b.id=:id and b.customerEmail=:email")
    Optional<Booking> findForUpdateByIdAndCustomerEmail(@org.springframework.data.repository.query.Param("id") UUID id,@org.springframework.data.repository.query.Param("email") String email);
    boolean existsByChargerIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThan(UUID chargerId, BookingStatus status, Instant end, Instant start);
    List<Booking> findByCustomerEmailOrderByStartsAtDesc(String email);
}

