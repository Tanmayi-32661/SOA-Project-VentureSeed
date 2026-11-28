package com.ventureseed.gateway;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@CrossOrigin(origins = "*")
public class LoadBalancerDemoController {
    private static final List<String> SERVICES = List.of(
            "AUTH-SERVICE",
            "CAMPAIGN-SERVICE",
            "CONTRIBUTION-SERVICE",
            "PAYMENT-SERVICE"
    );

    private final DiscoveryClient discoveryClient;
    private final LoadBalancerClient loadBalancerClient;
    private final AtomicLong requestCount = new AtomicLong();

    public LoadBalancerDemoController(
            DiscoveryClient discoveryClient,
            LoadBalancerClient loadBalancerClient
    ) {
        this.discoveryClient = discoveryClient;
        this.loadBalancerClient = loadBalancerClient;
    }

    @GetMapping("/api/load-balancer/services")
    public Map<String, Object> services() {
        List<Map<String, Object>> registeredServices = SERVICES.stream()
                .map(service -> Map.<String, Object>of(
                        "name", service,
                        "instances", discoveryClient.getInstances(service).stream()
                                .map(this::instanceDetails)
                                .toList()
                ))
                .toList();

        return Map.of(
                "algorithm", "Round Robin",
                "registryUrl", "http://localhost:8761/",
                "services", registeredServices
        );
    }

    @GetMapping("/api/load-balancer/select")
    public Map<String, Object> selectInstance(
            @RequestParam(defaultValue = "CAMPAIGN-SERVICE") String service
    ) {
        String serviceName = service.toUpperCase();
        if (!SERVICES.contains(serviceName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown service");
        }

        ServiceInstance selected = loadBalancerClient.choose(serviceName);
        if (selected == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    serviceName + " has no instances registered in Eureka"
            );
        }

        return Map.of(
                "requestNumber", requestCount.incrementAndGet(),
                "service", serviceName,
                "selectedInstance", instanceDetails(selected),
                "registeredInstanceCount", discoveryClient.getInstances(serviceName).size()
        );
    }

    private Map<String, Object> instanceDetails(ServiceInstance instance) {
        return Map.of(
                "instanceId", instance.getInstanceId() == null
                        ? instance.getHost() + ":" + instance.getPort()
                        : instance.getInstanceId(),
                "host", instance.getHost(),
                "port", instance.getPort(),
                "status", "UP"
        );
    }
}
