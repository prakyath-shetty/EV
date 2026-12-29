package com.voltway.station;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface DeviceActivityRepository extends JpaRepository<DeviceActivityLog,UUID>{List<DeviceActivityLog> findTop100ByChargerIdOrderByOccurredAtDesc(UUID chargerId);}
