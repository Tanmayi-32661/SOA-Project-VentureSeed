package com.ventureseed.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "jwt.secret=test-only-secret-with-at-least-thirty-two-characters",
                "eureka.client.enabled=false",
                "spring.cloud.discovery.enabled=false"
        }
)
class LoadBalancerDemoIntegrationTest {
    @Autowired
    private WebTestClient webTestClient;

    @Test
    void serviceRegistryEndpointIsAvailableToTheFrontend() {
        webTestClient.get()
                .uri("/api/load-balancer/services")
                .header("Origin", "http://localhost:5173")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("Access-Control-Allow-Origin", "*")
                .expectBody()
                .jsonPath("$.algorithm").isEqualTo("Round Robin")
                .jsonPath("$.services.length()").isEqualTo(4);
    }

    @Test
    void rootProvidesGatewayStatus() {
        webTestClient.get()
                .uri("/")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.service").isEqualTo("VentureSeed API Gateway");
    }
}
