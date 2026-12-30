package com.voltway.api;
import com.voltway.auth.AuthService;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.beans.factory.annotation.Value;import org.springframework.http.HttpHeaders;import org.springframework.http.ResponseCookie;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth") public class AuthController{
    private static final String COOKIE="voltway_refresh";private final AuthService auth;private final boolean secureCookie;public AuthController(AuthService a,@Value("${voltway.auth.cookie-secure:true}") boolean secureCookie){auth=a;this.secureCookie=secureCookie;}
    public record Credentials(@Email @NotBlank String email,@NotBlank @Size(min=12,max=128) String password){}
    public record Session(String accessToken,String tokenType,long expiresIn,String email,String role){static Session from(AuthService.TokenPair p){return new Session(p.accessToken(),p.tokenType(),p.expiresIn(),p.email(),p.role());}}
    @PostMapping("/register") public ResponseEntity<Session> register(@Valid @RequestBody Credentials c){return issue(auth.register(c.email(),c.password()));}
    @PostMapping("/login") public ResponseEntity<Session> login(@Valid @RequestBody Credentials c){return issue(auth.login(c.email(),c.password()));}
    @PostMapping("/refresh") public ResponseEntity<Session> refresh(@CookieValue(name=COOKIE,required=false) String token){if(token==null||token.isBlank())throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED,"refresh session missing");return issue(auth.rotate(token));}
    @PostMapping("/logout") public ResponseEntity<Void> logout(@CookieValue(name=COOKIE,required=false) String token){if(token!=null&&!token.isBlank())auth.logout(token);return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE,cookie("",0).toString()).build();}
    private ResponseEntity<Session> issue(AuthService.TokenPair pair){return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie(pair.refreshToken(),30L*24*60*60).toString()).body(Session.from(pair));}
    private ResponseCookie cookie(String value,long seconds){return ResponseCookie.from(COOKIE,value).httpOnly(true).secure(secureCookie).sameSite(secureCookie?"None":"Lax").path("/api/v1/auth").maxAge(seconds).build();}
}
