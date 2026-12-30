package com.voltway.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.lang.reflect.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    @Test void persistsRegistrationAndRotatesRefreshTokenOnce() {
        Map<String,UserAccount> accounts=new HashMap<>();Map<String,RefreshToken> refreshes=new HashMap<>();
        UserAccountRepository users=(UserAccountRepository)Proxy.newProxyInstance(UserAccountRepository.class.getClassLoader(),new Class<?>[]{UserAccountRepository.class},(proxy,m,a)->switch(m.getName()){
            case "existsByEmailIgnoreCase"->accounts.containsKey(((String)a[0]).toLowerCase(Locale.ROOT));
            case "findByEmailIgnoreCase"->Optional.ofNullable(accounts.get(((String)a[0]).toLowerCase(Locale.ROOT)));
            case "save"->{var user=(UserAccount)a[0];var id=UserAccount.class.getDeclaredField("id");id.setAccessible(true);id.set(user,UUID.randomUUID());accounts.put(user.getEmail(),user);yield user;}
            default->throw new UnsupportedOperationException(m.getName());
        });
        RefreshTokenRepository tokensRepo=(RefreshTokenRepository)Proxy.newProxyInstance(RefreshTokenRepository.class.getClassLoader(),new Class<?>[]{RefreshTokenRepository.class},(proxy,m,a)->switch(m.getName()){
            case "save"->{var token=(RefreshToken)a[0];var f=RefreshToken.class.getDeclaredField("tokenHash");f.setAccessible(true);refreshes.put((String)f.get(token),token);yield token;}
            case "findForUpdate"->Optional.ofNullable(refreshes.get((String)a[0]));
            default->throw new UnsupportedOperationException(m.getName());
        });
        var tokenService=new TokenService(new ObjectMapper(),"voltway-test-signing-secret-that-is-long-enough","test");
        var service=new AuthService(users,tokensRepo,new BCryptPasswordEncoder(4),tokenService);
        var initial=service.register("Driver@voltway.local","a-strong-password-1");
        assertEquals("driver@voltway.local",initial.email());
        assertEquals("CUSTOMER",initial.role());
        assertEquals("driver@voltway.local",tokenService.validate(initial.accessToken()).orElseThrow().subject());
        var loggedIn=service.login("driver@voltway.local","a-strong-password-1");
        var rotated=service.rotate(loggedIn.refreshToken());
        assertNotEquals(loggedIn.refreshToken(),rotated.refreshToken());
        assertThrows(IllegalArgumentException.class,()->service.rotate(loggedIn.refreshToken()));
        service.logout(rotated.refreshToken());
        assertThrows(IllegalArgumentException.class,()->service.rotate(rotated.refreshToken()));
        assertThrows(org.springframework.security.authentication.BadCredentialsException.class,()->service.login("driver@voltway.local","wrong-password-000"));
    }
}
