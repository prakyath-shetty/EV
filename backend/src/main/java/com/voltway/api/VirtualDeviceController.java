package com.voltway.api;
import com.voltway.station.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.util.*;
@RestController @RequestMapping("/api/v1/virtual-devices")
public class VirtualDeviceController {
    private final VirtualDeviceService devices; private final IntegrationProfileRepository profiles;
    public VirtualDeviceController(VirtualDeviceService d,IntegrationProfileRepository p){devices=d;profiles=p;}
    public record Register(@NotBlank @Size(max=120) String identifier,@NotBlank String connectorType,@DecimalMin("1.0") @DecimalMax("1000.0") BigDecimal powerKw){}
    public record Configure(@NotBlank String connectorType,@DecimalMin("1.0") @DecimalMax("1000.0") BigDecimal powerKw,@NotNull ChargerStatus status){}
    public record Profile(@NotBlank String name,@NotNull IntegrationType integrationType,@NotBlank String provider,@NotBlank String configuration,boolean enabled){}
    @GetMapping public List<Map<String,Object>> list(){return devices.all().stream().map(this::view).toList();}
    @PostMapping public Map<String,Object> register(@Valid @RequestBody Register r){return view(devices.register(r.identifier(),r.connectorType(),r.powerKw()));}
    @PutMapping("/{id}/assignment") public Map<String,Object> assign(@PathVariable UUID id,@RequestParam UUID stationId){return view(devices.assign(id,stationId));}
    @DeleteMapping("/{id}/assignment") public Map<String,Object> unassign(@PathVariable UUID id){return view(devices.unassign(id));}
    @PutMapping("/{id}/configuration") public Map<String,Object> configure(@PathVariable UUID id,@Valid @RequestBody Configure r){return view(devices.configure(id,r.connectorType(),r.powerKw(),r.status()));}
    @PutMapping("/{id}/integration-profile/{profileId}") public Map<String,Object> profile(@PathVariable UUID id,@PathVariable UUID profileId){return view(devices.profile(id,profileId));}
    @GetMapping("/{id}/activity") public List<Map<String,Object>> activity(@PathVariable UUID id){return devices.activity(id).stream().map(l->Map.<String,Object>of("id",l.getId(),"event",l.getEventType(),"detail",l.getDetail(),"simulated",l.isSimulated(),"occurredAt",l.getOccurredAt())).toList();}
    @GetMapping("/integration-profiles") public List<IntegrationProfile> profiles(){return profiles.findAll();}
    @PostMapping("/integration-profiles") public IntegrationProfile createProfile(@Valid @RequestBody Profile r){return profiles.save(new IntegrationProfile(r.name(),r.integrationType(),r.provider(),r.configuration(),r.enabled()));}
    private Map<String,Object> view(Charger c){return Map.of("id",c.getId(),"deviceIdentifier",c.getDeviceIdentifier(),"stationId",c.getStation()==null?"":c.getStation().getId(),"stationName",c.getStation()==null?"Unassigned":c.getStation().getName(),"connectorType",c.getConnectorType(),"powerKw",c.getMaxPowerKw(),"status",c.getStatus(),"healthScore",c.getHealthScore(),"simulated",c.isSimulated(),"integrationProfile",c.getIntegrationProfile()==null?"":c.getIntegrationProfile().getName());}
}
