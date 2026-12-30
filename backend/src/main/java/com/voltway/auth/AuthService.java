package com.voltway.auth;
import jakarta.transaction.Transactional; import org.springframework.security.authentication.BadCredentialsException;import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import java.time.Instant; import java.time.temporal.ChronoUnit; import java.util.*;
@Service public class AuthService {
    private final UserAccountRepository users;private final RefreshTokenRepository refreshTokens;private final PasswordEncoder passwords;private final TokenService tokens;
    public AuthService(UserAccountRepository u,RefreshTokenRepository r,PasswordEncoder p,TokenService t){users=u;refreshTokens=r;passwords=p;tokens=t;}
    @Transactional public TokenPair register(String email,String password){String normalized=email.toLowerCase(Locale.ROOT).trim();if(users.existsByEmailIgnoreCase(normalized))throw new IllegalArgumentException("account already exists");if(password.length()<12)throw new IllegalArgumentException("password must be at least 12 characters");var u=users.save(new UserAccount(normalized,passwords.encode(password),AccountRole.CUSTOMER));return issue(u);}
    @Transactional public TokenPair login(String email,String password){var u=users.findByEmailIgnoreCase(email).orElseThrow(()->new BadCredentialsException("email or password is incorrect"));if(!u.isEnabled()||!passwords.matches(password,u.getPasswordHash()))throw new BadCredentialsException("email or password is incorrect");return issue(u);}
    @Transactional public TokenPair rotate(String raw){var stored=refreshTokens.findForUpdate(tokens.hash(raw)).orElseThrow(()->new IllegalArgumentException("refresh token is invalid"));if(!stored.isUsable(Instant.now()))throw new IllegalArgumentException("refresh token expired or revoked");stored.revoke();return issue(stored.getUser());}
    @Transactional public void logout(String raw){refreshTokens.findForUpdate(tokens.hash(raw)).ifPresent(RefreshToken::revoke);}
    private TokenPair issue(UserAccount user){String refresh=tokens.refreshToken();refreshTokens.save(new RefreshToken(user,tokens.hash(refresh),Instant.now().plus(30,ChronoUnit.DAYS)));return new TokenPair(tokens.accessToken(user),refresh,"Bearer",900,user.getEmail(),user.getRole().name());}
    public record TokenPair(String accessToken,String refreshToken,String tokenType,long expiresIn,String email,String role){}
}
