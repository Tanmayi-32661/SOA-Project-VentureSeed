package com.ventureseed.contribution;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@FeignClient(name="CAMPAIGN-SERVICE")
public interface CampaignClient {
 @GetMapping("/campaigns/{id}") Map<String,Object> get(@PathVariable Long id);
 @PostMapping("/campaigns/{id}/contribution") Map<String,Object> apply(@PathVariable Long id,@RequestBody Map<String,Object> body,@RequestHeader("X-Internal-Service-Token") String internalToken);
}
