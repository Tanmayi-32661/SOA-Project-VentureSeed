package com.ventureseed.contribution;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/contributions")
public class ContributionController {
 private final ContributionRepository repo; private final PaymentClient payments; private final CampaignClient campaigns;
 private final String internalToken;
 public ContributionController(ContributionRepository r,PaymentClient p,CampaignClient c,@Value("${internal.service-token:}") String internalToken){repo=r;payments=p;campaigns=c;this.internalToken=internalToken;}

 @PostMapping
 public ResponseEntity<?> create(@RequestBody Map<String,Object> b,@RequestHeader("X-User-Id") Long userId){
   Long campaignId=((Number)b.get("campaignId")).longValue();
   double amount=((Number)b.get("amount")).doubleValue();
   Map<String,Object> campaign=campaigns.get(campaignId);
   if(!"ACTIVE".equals(String.valueOf(campaign.get("status"))))
      return ResponseEntity.badRequest().body(Map.of("message","Campaign is not accepting contributions"));
   double min=((Number)campaign.getOrDefault("minimumContribution",100)).doubleValue();
   if(amount<min) return ResponseEntity.badRequest().body(Map.of("message","Minimum contribution is "+min));
   Map<String,Object> pay=payments.process(Map.of("userId",userId,"campaignId",campaignId,"amount",amount,
       "paymentMethod",b.getOrDefault("paymentMethod","UPI"),"forceFailure",b.getOrDefault("forceFailure",false)),internalToken);
   Contribution c=new Contribution(); c.setCampaignId(campaignId); c.setUserId(userId); c.setAmount(amount);
   c.setPaymentMethod(String.valueOf(b.getOrDefault("paymentMethod","UPI")));
   c.setBackerName(String.valueOf(b.getOrDefault("backerName","Backer")));
   c.setStatus(String.valueOf(pay.get("status"))); 
   if(pay.get("id")!=null)c.setPaymentId(((Number)pay.get("id")).longValue());
   c=repo.save(c);
   if("SUCCESS".equals(c.getStatus()))
      campaigns.apply(campaignId,Map.of("amount",amount,"contributionId",c.getId(),"backerName",c.getBackerName()),internalToken);
   return ResponseEntity.ok(c);
 }

 @GetMapping("/campaign/{campaignId}")
 public List<Contribution> campaign(@PathVariable Long campaignId){
   return repo.findTop20ByCampaignIdAndStatusOrderByCreatedDateDesc(campaignId,"SUCCESS");
 }
 @GetMapping("/user/{userId}") public List<Contribution> user(@PathVariable Long userId,@RequestHeader("X-User-Id") Long requester,@RequestHeader("X-User-Role") String role){if(!requester.equals(userId)&&!"ADMIN".equals(role))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Insufficient permissions");return repo.findByUserIdOrderByCreatedDateDesc(userId);}
 @GetMapping("/{id}") public Contribution get(@PathVariable Long id,@RequestHeader("X-User-Id") Long requester,@RequestHeader("X-User-Role") String role){Contribution c=repo.findById(id).orElseThrow();if(!requester.equals(c.getUserId())&&!"ADMIN".equals(role))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Insufficient permissions");return c;}
}
