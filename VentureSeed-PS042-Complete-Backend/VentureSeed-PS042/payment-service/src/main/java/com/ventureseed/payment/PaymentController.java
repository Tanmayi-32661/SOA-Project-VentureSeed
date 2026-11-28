package com.ventureseed.payment;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/payments")
public class PaymentController {
 private final PaymentRepository repo;
 public PaymentController(PaymentRepository repo){this.repo=repo;}
 @PostMapping("/process")
 public Payment process(@RequestBody Map<String,Object> b){
   double amount=((Number)b.get("amount")).doubleValue();
   if(amount<=0) throw new IllegalArgumentException("Amount must be positive");
   Payment p=new Payment(); p.setUserId(((Number)b.get("userId")).longValue());
   p.setCampaignId(((Number)b.get("campaignId")).longValue()); p.setAmount(amount);
   p.setMethod(String.valueOf(b.getOrDefault("paymentMethod","UPI")));
   boolean fail=Boolean.parseBoolean(String.valueOf(b.getOrDefault("forceFailure","false")));
   p.setStatus(fail?"FAILED":"SUCCESS");
   p.setTransactionRef(fail?null:"MOCK-"+UUID.randomUUID());
   return repo.save(p);
 }
 @GetMapping("/{id}") public Payment get(@PathVariable Long id,@RequestHeader("X-User-Id") Long userId,@RequestHeader("X-User-Role") String role){Payment p=repo.findById(id).orElseThrow();if(!userId.equals(p.getUserId())&&!"ADMIN".equals(role))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Insufficient permissions");return p;}
 @PostMapping("/{id}/refund") public Payment refund(@PathVariable Long id,@RequestHeader("X-User-Role") String role){
   if(!"ADMIN".equals(role))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Administrator role required");
   Payment p=repo.findById(id).orElseThrow(); p.setStatus("REFUNDED"); return repo.save(p);
 }
}
