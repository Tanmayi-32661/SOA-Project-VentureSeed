package com.ventureseed.gateway;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import reactor.core.publisher.Mono;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JwtGatewayFilterTest {
 private static final String SECRET="test-only-secret-with-at-least-thirty-two-characters";
 private final JwtGatewayFilter filter=new JwtGatewayFilter(SECRET);
 @Test void publicCampaignReadRemainsOpen(){var exchange=MockServerWebExchange.from(MockServerHttpRequest.get("/api/campaigns").build());GatewayFilterChain chain=mock(GatewayFilterChain.class);when(chain.filter(any())).thenReturn(Mono.empty());filter.filter(exchange,chain).block(Duration.ofSeconds(2));verify(chain).filter(any());}
 @Test void protectedWriteReturns401WithoutJwt(){var exchange=MockServerWebExchange.from(MockServerHttpRequest.post("/api/campaigns").build());GatewayFilterChain chain=mock(GatewayFilterChain.class);filter.filter(exchange,chain).block(Duration.ofSeconds(2));assertEquals(HttpStatus.UNAUTHORIZED,exchange.getResponse().getStatusCode());verifyNoInteractions(chain);}
 @Test void creatorRoleCanCreateAndBackerReceives403(){GatewayFilterChain chain=mock(GatewayFilterChain.class);when(chain.filter(any())).thenReturn(Mono.empty());var backer=exchange("BACKER","/api/campaigns",true);filter.filter(backer,chain).block(Duration.ofSeconds(2));assertEquals(HttpStatus.FORBIDDEN,backer.getResponse().getStatusCode());var creator=exchange("CREATOR","/api/campaigns",true);filter.filter(creator,chain).block(Duration.ofSeconds(2));assertNull(creator.getResponse().getStatusCode());verify(chain).filter(any());}
 private MockServerWebExchange exchange(String role,String path,boolean post){String token=Jwts.builder().subject("7").claim("email","user@example.test").claim("role",role).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+60_000)).signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8))).compact();var request=(post?MockServerHttpRequest.post(path):MockServerHttpRequest.get(path)).header("Authorization","Bearer "+token).build();return MockServerWebExchange.from(request);}
}
