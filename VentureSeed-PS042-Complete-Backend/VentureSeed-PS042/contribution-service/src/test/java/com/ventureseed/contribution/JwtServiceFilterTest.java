package com.ventureseed.contribution;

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
 @Test void contributionWriteRejectsDirectUnauthenticatedAccess(){JwtServiceFilter filter=new JwtServiceFilter(SECRET,"");MockHttpServletRequest request=req("POST","/contributions");MockHttpServletResponse response=new MockHttpServletResponse();assertDoesNotThrow(()->filter.doFilter(request,response,new MockFilterChain()));assertEquals(401,response.getStatus());}
 @Test void publicCampaignContributionReadStaysOpen(){JwtServiceFilter filter=new JwtServiceFilter(SECRET,"");MockHttpServletResponse response=new MockHttpServletResponse();MockFilterChain chain=new MockFilterChain();assertDoesNotThrow(()->filter.doFilter(req("GET","/contributions/campaign/4"),response,chain));assertEquals(200,response.getStatus());assertNotNull(chain.getRequest());}
 @Test void userIdentityComesFromTokenInsteadOfDirectRequestHeaders(){JwtServiceFilter filter=new JwtServiceFilter(SECRET,"");MockHttpServletRequest request=req("GET","/contributions/user/7");request.addHeader("X-User-Id","999");request.addHeader("X-User-Role","ADMIN");request.addHeader("Authorization","Bearer "+token("7","BACKER"));MockFilterChain chain=new MockFilterChain();MockHttpServletResponse response=new MockHttpServletResponse();assertDoesNotThrow(()->filter.doFilter(request,response,chain));assertEquals("7",((HttpServletRequest)chain.getRequest()).getHeader("X-User-Id"));assertEquals("BACKER",((HttpServletRequest)chain.getRequest()).getHeader("X-User-Role"));}
 private MockHttpServletRequest req(String method,String path){MockHttpServletRequest r=new MockHttpServletRequest();r.setMethod(method);r.setServletPath(path);return r;}
 private String token(String id,String role){return Jwts.builder().subject(id).claim("role",role).claim("email","user@example.test").issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+60_000)).signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8))).compact();}
}
