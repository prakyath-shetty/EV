package com.voltway.api;
import com.voltway.booking.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.web.bind.annotation.*; import java.time.Instant; import java.util.*;
@RestController @RequestMapping("/api/v1/bookings")
public class BookingController {
    private final BookingService service; public BookingController(BookingService service){this.service=service;}
    public record CreateBooking(@NotNull UUID chargerId,@NotNull Instant startsAt,@NotNull Instant endsAt,@NotBlank @Size(max=120) String idempotencyKey){}
    @PostMapping public Map<String,Object> create(@Valid @RequestBody CreateBooking r,java.security.Principal principal){var b=service.create(r.chargerId(),principal.getName(),r.startsAt(),r.endsAt(),r.idempotencyKey());return view(b);}
    @GetMapping public List<Map<String,Object>> list(java.security.Principal principal){return service.byCustomer(principal.getName()).stream().map(BookingController::view).toList();}
    @DeleteMapping("/{id}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void cancel(@PathVariable UUID id,java.security.Principal principal){service.cancel(id,principal.getName());}
    private static Map<String,Object> view(Booking b){return Map.of("id",b.getId(),"status",b.getStatus(),"chargerId",b.getCharger().getId(),"startsAt",b.getStartsAt(),"endsAt",b.getEndsAt());}
}

