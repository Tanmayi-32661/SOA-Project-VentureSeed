package com.ventureseed.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoadBalancerDemoControllerTest {
    private final DiscoveryClient discoveryClient = mock(DiscoveryClient.class);
    private final LoadBalancerClient loadBalancerClient = mock(LoadBalancerClient.class);
    private final LoadBalancerDemoController controller =
            new LoadBalancerDemoController(discoveryClient, loadBalancerClient);

    @Test
    void selectionReportsTheInstanceChosenBySpringCloud() {
        ServiceInstance instance = mock(ServiceInstance.class);
        when(instance.getInstanceId()).thenReturn("campaign-instance-2");
        when(instance.getHost()).thenReturn("127.0.0.1");
        when(instance.getPort()).thenReturn(8086);
        when(discoveryClient.getInstances("CAMPAIGN-SERVICE")).thenReturn(List.of(instance));
        when(loadBalancerClient.choose("CAMPAIGN-SERVICE")).thenReturn(instance);

        Map<String, Object> result = controller.selectInstance("CAMPAIGN-SERVICE");

        assertEquals(1L, result.get("requestNumber"));
        assertEquals("CAMPAIGN-SERVICE", result.get("service"));
        assertEquals(1, result.get("registeredInstanceCount"));
        assertEquals("campaign-instance-2", ((Map<?, ?>) result.get("selectedInstance")).get("instanceId"));
    }

    @Test
    void selectionRejectsUnknownServiceNames() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controller.selectInstance("UNKNOWN-SERVICE")
        );

        assertEquals(400, error.getStatusCode().value());
    }

    @Test
    void selectionReportsWhenServiceHasNoInstances() {
        when(loadBalancerClient.choose("PAYMENT-SERVICE")).thenReturn(null);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controller.selectInstance("PAYMENT-SERVICE")
        );

        assertEquals(503, error.getStatusCode().value());
    }
}
