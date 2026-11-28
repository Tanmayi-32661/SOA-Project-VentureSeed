package com.ventureseed.gateway;
import org.springframework.context.annotation.*;
import org.springframework.cloud.gateway.route.*;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.client.discovery.ReactiveDiscoveryClient;
import org.springframework.cloud.gateway.discovery.DiscoveryLocatorProperties;
import java.util.function.Predicate;

@Configuration
public class GatewayConfig {
 private final JwtGatewayFilter jwt;
 public GatewayConfig(JwtGatewayFilter jwt){this.jwt=jwt;}
 @Bean RouteLocator routes(RouteLocatorBuilder b){
   return b.routes()
    .route("auth",r->r.path("/api/auth/**").filters(f->f.stripPrefix(1)).uri("lb://AUTH-SERVICE"))
    .route("campaigns",r->r.path("/api/campaigns/**").filters(f->f.filter(jwt).stripPrefix(1)).uri("lb://CAMPAIGN-SERVICE"))
    .route("contributions",r->r.path("/api/contributions/**").filters(f->f.filter(jwt).stripPrefix(1)).uri("lb://CONTRIBUTION-SERVICE"))
    .route("payments",r->r.path("/api/payments/**").filters(f->f.filter(jwt).stripPrefix(1)).uri("lb://PAYMENT-SERVICE"))
    .route("websocket",r->r.path("/ws/**").uri("lb://CAMPAIGN-SERVICE"))
    .build();
 }
}
