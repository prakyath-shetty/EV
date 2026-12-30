package com.voltway.api;
import com.voltway.auth.AuthService;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth") public class AuthController{
    private final AuthService auth;public AuthController(AuthService a){auth=a;}
    public record Credentials(@Email @NotBlank String email,@NotBlank @Size(min=12,max=128) String password){}
    public record Refresh(@NotBlank String refreshToken){}
    @PostMapping("/register") public AuthService.TokenPair register(@Valid @RequestBody Credentials c){return auth.register(c.email(),c.password());}
    @PostMapping("/login") public AuthService.TokenPair login(@Valid @RequestBody Credentials c){return auth.login(c.email(),c.password());}
    @PostMapping("/refresh") public AuthService.TokenPair refresh(@Valid @RequestBody Refresh r){return auth.rotate(r.refreshToken());}
    @PostMapping("/logout") @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void logout(@Valid @RequestBody Refresh r){auth.logout(r.refreshToken());}
}
