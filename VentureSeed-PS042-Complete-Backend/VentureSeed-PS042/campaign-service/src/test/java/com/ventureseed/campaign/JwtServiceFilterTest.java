package com.ventureseed.campaign;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceFilterTest {
 private static final String SECRET="test-only-secret-with-at-least-thirty-two-characters";
 @Test void protectedDirectDownstreamRequestRequiresValidTokenAndIgnoresSpoofedIdentityHeaders(){
  JwtServiceFilter filter=new JwtServiceFilter(SECRET,"internal-token-for-tests");MockHttpServletRequest request=new MockHttpServletRequest();request.setServletPath("/campaigns/5/verification-submission");request.addHeader("X-User-Id","999");request.addHeader("X-User-Role","ADMIN");
  MockHttpServletResponse missing=new MockHttpServletResponse();assertDoesNotThrow(()->filter.doFilter(request,missing,new MockFilterChain()));assertEquals(401,missing.getStatus());
  String token=Jwts.builder().subject("7").claim("email","creator@example.test").claim("role","CREATOR").issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+60_000)).signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8))).compact();request.addHeader("Authorization","Bearer "+token);MockHttpServletResponse valid=new MockHttpServletResponse();MockFilterChain chain=new MockFilterChain();assertDoesNotThrow(()->filter.doFilter(request,valid,chain));assertEquals(200,valid.getStatus());assertEquals("7",((HttpServletRequest)chain.getRequest()).getHeader("X-User-Id"));assertEquals("CREATOR",((HttpServletRequest)chain.getRequest()).getHeader("X-User-Role"));
 }
 @Test void publicCampaignReadsRemainAvailableWithoutToken(){JwtServiceFilter filter=new JwtServiceFilter(SECRET,"internal-token-for-tests");MockHttpServletRequest request=new MockHttpServletRequest();request.setMethod("GET");request.setServletPath("/campaigns");MockHttpServletResponse response=new MockHttpServletResponse();MockFilterChain chain=new MockFilterChain();assertDoesNotThrow(()->filter.doFilter(request,response,chain));assertEquals(200,response.getStatus());assertNotNull(chain.getRequest());}
 @Test void internalContributionUpdateRejectsExternalCalls(){JwtServiceFilter filter=new JwtServiceFilter(SECRET,"internal-token-for-tests");MockHttpServletRequest request=new MockHttpServletRequest();request.setServletPath("/campaigns/3/contribution");MockHttpServletResponse missing=new MockHttpServletResponse();assertDoesNotThrow(()->filter.doFilter(request,missing,new MockFilterChain()));assertEquals(401,missing.getStatus());request.addHeader("X-Internal-Service-Token","internal-token-for-tests");MockHttpServletResponse accepted=new MockHttpServletResponse();MockFilterChain chain=new MockFilterChain();assertDoesNotThrow(()->filter.doFilter(request,accepted,chain));assertEquals(200,accepted.getStatus());}
}
