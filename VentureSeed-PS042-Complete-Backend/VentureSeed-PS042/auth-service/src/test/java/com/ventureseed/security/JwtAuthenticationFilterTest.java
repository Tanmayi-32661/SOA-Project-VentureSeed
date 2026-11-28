package com.ventureseed.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

class JwtAuthenticationFilterTest {
 private static final String SECRET="test-only-secret-with-at-least-thirty-two-characters";
 @Test void protectedAuthMeRejectsMissingMalformedExpiredTamperedAndWrongSignature(){
  JwtService jwt=new JwtService(SECRET,60_000);JwtAuthenticationFilter filter=new JwtAuthenticationFilter(jwt);
  assertUnauthorized(filter,null);
  String valid=jwt.generate(9L,"user@example.test","BACKER");
  assertUnauthorized(filter,"bad-token");
  String expired=Jwts.builder().subject("9").claim("email","user@example.test").claim("role","BACKER").issuedAt(new Date(System.currentTimeMillis()-5000)).expiration(new Date(System.currentTimeMillis()-1000)).signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8))).compact();assertUnauthorized(filter,expired);
  String[] pieces=valid.split("\\.");pieces[2]=(pieces[2].startsWith("A")?"B":"A")+pieces[2].substring(1);assertUnauthorized(filter,String.join(".",pieces));
  assertUnauthorized(filter,new JwtService("wrong-test-secret-long-enough-for-hmac-key",60_000).generate(9L,"user@example.test","BACKER"));
 }
 @Test void protectedAuthMeAcceptsValidSignedToken(){
  JwtAuthenticationFilter filter=new JwtAuthenticationFilter(new JwtService(SECRET,60_000));MockHttpServletRequest request=request();request.addHeader("Authorization","Bearer "+new JwtService(SECRET,60_000).generate(9L,"user@example.test","BACKER"));
  MockHttpServletResponse response=new MockHttpServletResponse();MockFilterChain chain=new MockFilterChain();
  assertDoesNotThrow(()->filter.doFilter(request,response,chain));assertEquals(200,response.getStatus());assertNotNull(chain.getRequest());
 }
 @Test void registrationAndLoginRemainPublic(){JwtAuthenticationFilter filter=new JwtAuthenticationFilter(new JwtService(SECRET,60_000));for(String path:new String[]{"/auth/register","/auth/login"}){MockHttpServletRequest request=new MockHttpServletRequest();request.setServletPath(path);MockHttpServletResponse response=new MockHttpServletResponse();MockFilterChain chain=new MockFilterChain();assertDoesNotThrow(()->filter.doFilter(request,response,chain));assertNotEquals(401,response.getStatus());assertNotNull(chain.getRequest());}}
 private void assertUnauthorized(JwtAuthenticationFilter filter,String token){MockHttpServletRequest request=request();if(token!=null)request.addHeader("Authorization","Bearer "+token);MockHttpServletResponse response=new MockHttpServletResponse();MockFilterChain chain=new MockFilterChain();assertDoesNotThrow(()->filter.doFilter(request,response,chain));assertEquals(401,response.getStatus());assertNull(chain.getRequest());}
 private MockHttpServletRequest request(){MockHttpServletRequest r=new MockHttpServletRequest();r.setServletPath("/auth/me");return r;}
}
