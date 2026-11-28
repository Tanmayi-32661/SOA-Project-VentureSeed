package com.ventureseed.payment;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceFilterTest {
 private static final String SECRET="test-only-secret-with-at-least-thirty-two-characters";
 @Test void paymentProcessIsInternalOnly(){JwtServiceFilter filter=new JwtServiceFilter(SECRET,"internal-token");MockHttpServletRequest request=req("POST","/payments/process");MockHttpServletResponse noToken=new MockHttpServletResponse();assertDoesNotThrow(()->filter.doFilter(request,noToken,new MockFilterChain()));assertEquals(401,noToken.getStatus());request.addHeader("X-Internal-Service-Token","internal-token");MockHttpServletResponse accepted=new MockHttpServletResponse();MockFilterChain chain=new MockFilterChain();assertDoesNotThrow(()->filter.doFilter(request,accepted,chain));assertEquals(200,accepted.getStatus());assertNotNull(chain.getRequest());}
 @Test void paymentLookupRequiresJwtAndIgnoresSpoofedHeaders(){JwtServiceFilter filter=new JwtServiceFilter(SECRET,"internal-token");MockHttpServletRequest request=req("GET","/payments/6");request.addHeader("X-User-Id","1");MockHttpServletResponse denied=new MockHttpServletResponse();assertDoesNotThrow(()->filter.doFilter(request,denied,new MockFilterChain()));assertEquals(401,denied.getStatus());request.addHeader("Authorization","Bearer "+token());MockHttpServletResponse allowed=new MockHttpServletResponse();MockFilterChain chain=new MockFilterChain();assertDoesNotThrow(()->filter.doFilter(request,allowed,chain));assertEquals("5",((HttpServletRequest)chain.getRequest()).getHeader("X-User-Id"));assertEquals("BACKER",((HttpServletRequest)chain.getRequest()).getHeader("X-User-Role"));}
 private MockHttpServletRequest req(String method,String path){MockHttpServletRequest r=new MockHttpServletRequest();r.setMethod(method);r.setServletPath(path);return r;}
 private String token(){return Jwts.builder().subject("5").claim("role","BACKER").claim("email","user@example.test").issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+60_000)).signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8))).compact();}
}
