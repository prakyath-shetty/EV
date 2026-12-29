package com.voltway.api;
import com.voltway.vehicle.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.util.*;
@RestController @RequestMapping("/api/v1/vehicles")
public class VehicleController {
    private final VehicleService service; public VehicleController(VehicleService service){this.service=service;}
    public record VehicleInput(@NotBlank @Size(max=100) String manufacturer,@NotBlank @Size(max=120) String model,@Min(1990) @Max(2100) int modelYear,@NotNull @DecimalMin("1") BigDecimal batteryCapacityKwh,@NotNull @DecimalMin("1") BigDecimal maxChargingPowerKw,@NotBlank String connectorType,@NotNull @DecimalMin("1") BigDecimal estimatedRangeKm,@NotNull @DecimalMin("1") BigDecimal consumptionKwhPer100km,boolean favourite){}
    @GetMapping public List<Vehicle> list(Authentication auth){return service.list(auth.getName());}
    @PostMapping public Vehicle create(@Valid @RequestBody VehicleInput r,Authentication auth){return service.create(auth.getName(),r.manufacturer(),r.model(),r.modelYear(),r.batteryCapacityKwh(),r.maxChargingPowerKw(),r.connectorType(),r.estimatedRangeKm(),r.consumptionKwhPer100km());}
    @PutMapping("/{id}") public Vehicle update(@PathVariable UUID id,@Valid @RequestBody VehicleInput r,Authentication auth){return service.update(auth.getName(),id,r.manufacturer(),r.model(),r.modelYear(),r.batteryCapacityKwh(),r.maxChargingPowerKw(),r.connectorType(),r.estimatedRangeKm(),r.consumptionKwhPer100km(),r.favourite());}
    @DeleteMapping("/{id}") @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void delete(@PathVariable UUID id,Authentication auth){service.delete(auth.getName(),id);}
}
