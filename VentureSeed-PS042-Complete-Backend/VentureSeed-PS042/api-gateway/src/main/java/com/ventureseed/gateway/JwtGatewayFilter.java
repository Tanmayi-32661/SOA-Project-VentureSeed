package com.ventureseed.gateway;
import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import javax.crypto.SecretKey;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;

@Component
public class JwtGatewayFilter implements GatewayFilter {
 private final SecretKey key;
 public JwtGatewayFilter(@Value("${jwt.secret}") String secret){
   if(secret==null||secret.length()<32)throw new IllegalArgumentException("JWT_SECRET must contain at least 32 characters");
   this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
 }
 public Mono<Void> filter(ServerWebExchange ex, GatewayFilterChain chain){
   String path=ex.getRequest().getURI().getPath();
   HttpMethod method=ex.getRequest().getMethod();
   if(method==HttpMethod.POST&&(path.equals("/api/auth/register")||path.equals("/api/auth/login"))) return chain.filter(ex);
   if(method==HttpMethod.GET && (path.equals("/api/campaigns")||path.matches("/api/campaigns/[0-9]+")||path.matches("/api/campaigns/[0-9]+/(trust|evidence|verification-history|updates)")||path.startsWith("/api/contributions/campaign/")))
    return chain.filter(ex);
   if(path.endsWith("/contribution")||path.endsWith("/payments/process")) { ex.getResponse().setStatusCode(HttpStatus.FORBIDDEN); return ex.getResponse().setComplete(); }
   String h=ex.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
   if(h==null || !h.startsWith("Bearer ")) return unauthorized(ex);
   try{
     Claims c=Jwts.parser().verifyWith(key).build().parseSignedClaims(h.substring(7)).getPayload();
     String role=String.valueOf(c.get("role"));
     if(path.contains("/admin/")&&!"ADMIN".equals(role)){ex.getResponse().setStatusCode(HttpStatus.FORBIDDEN);return ex.getResponse().setComplete();}
     if(method==HttpMethod.POST&&path.equals("/api/campaigns")&&!("CREATOR".equals(role)||"ADMIN".equals(role))){ex.getResponse().setStatusCode(HttpStatus.FORBIDDEN);return ex.getResponse().setComplete();}
     var req=ex.getRequest().mutate()
       .headers(headers->{headers.remove("X-User-Id");headers.remove("X-User-Role");headers.remove("X-User-Email");headers.remove("X-Internal-Service");headers.add("X-User-Id",c.getSubject());headers.add("X-User-Role",role);headers.add("X-User-Email",String.valueOf(c.get("email")));}).build();
     return chain.filter(ex.mutate().request(req).build());
   }catch(Exception e){return unauthorized(ex);}
 }
 private Mono<Void> unauthorized(ServerWebExchange ex){ex.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);return ex.getResponse().setComplete();}
}
