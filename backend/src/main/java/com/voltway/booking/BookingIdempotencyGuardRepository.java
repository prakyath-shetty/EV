package com.voltway.booking;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collection;
import java.util.Optional;

public interface BookingIdempotencyGuardRepository extends JpaRepository<BookingIdempotencyGuard,String> {
    @Modifying
    @Query(value="INSERT INTO booking_idempotency_guards (idempotency_key) VALUES (:key) ON CONFLICT DO NOTHING",nativeQuery=true)
    int createIfAbsent(@Param("key") String key);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from BookingIdempotencyGuard g where g.idempotencyKey = :key")
    Optional<BookingIdempotencyGuard> lockByKey(@Param("key") String key);

    @Transactional
    void deleteAllByIdempotencyKeyIn(Collection<String> keys);

    default void acquire(String key) {
        createIfAbsent(key);
        lockByKey(key).orElseThrow();
    }
}
