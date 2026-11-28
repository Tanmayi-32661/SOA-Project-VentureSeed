package com.ventureseed.contribution;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@FeignClient(name="PAYMENT-SERVICE")
public interface PaymentClient {
 @PostMapping("/payments/process") Map<String,Object> process(@RequestBody Map<String,Object> body,@RequestHeader("X-Internal-Service-Token") String internalToken);
}
