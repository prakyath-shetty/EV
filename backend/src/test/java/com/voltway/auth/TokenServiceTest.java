package com.voltway.auth;
import com.fasterxml.jackson.databind.ObjectMapper;import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class TokenServiceTest {
    private final TokenService tokens=new TokenService(new ObjectMapper(),"voltway-test-signing-secret-that-is-long-enough","test");
    @Test void signsAndValidatesAccessTokenClaims(){var user=new UserAccount("pilot@voltway.local","hash",AccountRole.CUSTOMER);var token=tokens.accessToken(user);var claims=tokens.validate(token).orElseThrow();assertEquals("pilot@voltway.local",claims.subject());assertEquals("CUSTOMER",claims.role());}
    @Test void rejectsTamperedToken(){var user=new UserAccount("pilot@voltway.local","hash",AccountRole.CUSTOMER);var token=tokens.accessToken(user);assertTrue(tokens.validate(token+"x").isEmpty());}
}
