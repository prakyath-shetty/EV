package com.voltway.api;
import com.voltway.booking.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.web.bind.annotation.*; import java.time.Instant; import java.util.*;
@RestController @RequestMapping("/api/v1/bookings")
public class BookingController {
    private final BookingService service; public BookingController(BookingService service){this.service=service;}
    public record CreateBooking(@NotNull UUID chargerId,@Email @NotBlank String customerEmail,@NotNull Instant startsAt,@NotNull Instant endsAt,@NotBlank String idempotencyKey){}
    @PostMapping public Map<String,Object> create(@Valid @RequestBody CreateBooking r){var b=service.create(r.chargerId(),r.customerEmail(),r.startsAt(),r.endsAt(),r.idempotencyKey());return Map.of("id",b.getId(),"status",b.getStatus(),"chargerId",b.getCharger().getId(),"startsAt",b.getStartsAt(),"endsAt",b.getEndsAt());}
    @GetMapping public List<Map<String,Object>> list(@RequestParam @Email String email){return service.byCustomer(email).stream().map(b->Map.<String,Object>of("id",b.getId(),"status",b.getStatus(),"startsAt",b.getStartsAt(),"endsAt",b.getEndsAt(),"chargerId",b.getCharger().getId())).toList();}
    @DeleteMapping("/{id}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void cancel(@PathVariable UUID id){service.cancel(id);}
}

