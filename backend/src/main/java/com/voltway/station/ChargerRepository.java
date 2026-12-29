package com.voltway.station;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface ChargerRepository extends JpaRepository<Charger, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Charger c join fetch c.station where c.id = :id")
    Optional<Charger> findForUpdate(@Param("id") UUID id);
    List<Charger> findByStationId(UUID stationId);
}

