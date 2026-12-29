package com.voltway.vehicle;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface VehicleRepository extends JpaRepository<Vehicle,UUID>{List<Vehicle> findByOwnerEmailOrderByCreatedAtDesc(String ownerEmail);Optional<Vehicle> findByIdAndOwnerEmail(UUID id,String ownerEmail);}
