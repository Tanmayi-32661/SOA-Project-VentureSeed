package com.ventureseed.gateway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class GatewayInfoController {
    @GetMapping("/")
    public Map<String, Object> status() {
        return Map.of(
                "service", "VentureSeed API Gateway",
                "status", "UP",
                "api", "/api",
                "eurekaDashboard", "http://localhost:8761/",
                "routes", List.of(
                        "/api/auth/**",
                        "/api/campaigns/**",
                        "/api/contributions/**",
                        "/api/payments/**",
                        "/ws/**"
                )
        );
    }
}
