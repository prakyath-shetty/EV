package com.voltway.station;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.UUID;
public interface IntegrationProfileRepository extends JpaRepository<IntegrationProfile,UUID> {}
