package com.ventureseed.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.util.Date;

class JwtServiceTest {
    private static final String SECRET="test-only-secret-with-at-least-thirty-two-characters";

    @Test void signedTokenContainsUserRoleIssueAndExpiryClaims(){
        JwtService jwt=new JwtService(SECRET,60_000);
        var claims=jwt.parse(jwt.generate(42L,"backer@example.test","BACKER"));
        assertEquals("42",claims.getSubject());assertEquals("backer@example.test",claims.get("email"));assertEquals("BACKER",claims.get("role"));
        assertNotNull(claims.getIssuedAt());assertNotNull(claims.getExpiration());assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
    }
    @Test void malformedTamperedExpiredAndWronglySignedTokensAreRejected(){
        JwtService jwt=new JwtService(SECRET,60_000);String token=jwt.generate(1L,"user@example.test","BACKER");
        assertThrows(JwtException.class,()->jwt.parse("not-a-jwt"));
        String tampered=tamper(token);assertThrows(JwtException.class,()->jwt.parse(tampered));
        assertThrows(JwtException.class,()->new JwtService("different-test-secret-with-at-least-32-characters",60_000).parse(token));
        String expired=Jwts.builder().subject("1").claim("email","user@example.test").claim("role","BACKER").issuedAt(new Date(System.currentTimeMillis()-5000)).expiration(new Date(System.currentTimeMillis()-1000)).signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8))).compact();assertThrows(ExpiredJwtException.class,()->jwt.parse(expired));
    }
    private String tamper(String token){String[] p=token.split("\\.");p[2]=(p[2].startsWith("A")?"B":"A")+p[2].substring(1);return String.join(".",p);}
}
