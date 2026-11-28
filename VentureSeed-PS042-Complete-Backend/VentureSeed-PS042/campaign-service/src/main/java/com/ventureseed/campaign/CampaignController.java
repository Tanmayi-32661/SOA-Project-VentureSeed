package com.ventureseed.campaign;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.*;

@RestController @RequestMapping("/campaigns")
public class CampaignController {
 private final CampaignRepository repo; private final SimpMessagingTemplate ws;
 private final CampaignEvidenceRepository evidenceRepo; private final CampaignVerificationHistoryRepository historyRepo;
 private final CampaignReportRepository reportRepo; private final CampaignUpdateRepository updateRepo;
 public CampaignController(CampaignRepository repo,SimpMessagingTemplate ws,CampaignEvidenceRepository evidenceRepo,
   CampaignVerificationHistoryRepository historyRepo,CampaignReportRepository reportRepo,CampaignUpdateRepository updateRepo){
   this.repo=repo;this.ws=ws;this.evidenceRepo=evidenceRepo;this.historyRepo=historyRepo;this.reportRepo=reportRepo;this.updateRepo=updateRepo;
 }

 @GetMapping public List<Campaign> list(@RequestParam(defaultValue="created") String sort){
   return "funded".equals(sort)?repo.findAllByOrderByCurrentAmountDesc():repo.findAllByOrderByCreatedDateDesc();
 }
 @GetMapping("/{id}") public Campaign get(@PathVariable Long id){return campaign(id);}
 @GetMapping("/creator/{creatorId}") public List<Campaign> creator(@PathVariable Long creatorId,@RequestHeader("X-User-Id") Long userId,@RequestHeader("X-User-Role") String role){
   if(!userId.equals(creatorId)&&!isAdmin(role)) throw forbidden(); return repo.findByCreatorIdOrderByCreatedDateDesc(creatorId);
 }

 @PostMapping public Campaign create(@RequestBody Campaign c,@RequestHeader("X-User-Id") Long userId,@RequestHeader("X-User-Role") String role){
   if(!role.equals("CREATOR")&&!isAdmin(role)) throw forbidden();
   c.setId(null); c.setCreatorId(userId); c.setStatus("PENDING"); c.setVerificationStatus("UNVERIFIED"); c.setFraudConfirmed(false);Campaign saved=repo.save(c);recordHistory(saved,"UNVERIFIED",null,"Campaign created; verification has not been completed");return saved;
 }
 @PutMapping("/{id}") @Transactional public Campaign update(@PathVariable Long id,@RequestBody Campaign incoming,@RequestHeader("X-User-Id") Long userId,@RequestHeader("X-User-Role") String role){
   Campaign c=campaign(id); requireOwnerOrAdmin(c,userId,role);
   boolean changed=c.getVerificationStatus().equals("VERIFIED")&&(!Objects.equals(c.getTitle(),incoming.getTitle())||!Objects.equals(c.getShortDescription(),incoming.getShortDescription())||!Objects.equals(c.getDescription(),incoming.getDescription())||!Objects.equals(c.getCategory(),incoming.getCategory())||!Objects.equals(c.getEndDate(),incoming.getEndDate())||Double.compare(c.getTargetAmount(),incoming.getTargetAmount())!=0);
   if(incoming.getTitle()!=null)c.setTitle(incoming.getTitle()); c.setShortDescription(incoming.getShortDescription()); c.setDescription(incoming.getDescription());
   c.setCategory(incoming.getCategory());c.setLocation(incoming.getLocation());c.setCreatorName(incoming.getCreatorName());c.setImageUrl(incoming.getImageUrl());
   if(incoming.getTargetAmount()>0)c.setTargetAmount(incoming.getTargetAmount()); if(incoming.getMinimumContribution()>0)c.setMinimumContribution(incoming.getMinimumContribution()); c.setEndDate(incoming.getEndDate());
   if(changed){c.setVerificationStatus("UNDER_REVIEW");c.setVerificationReason("Material campaign details changed after verification; administrator review is required.");recordHistory(c,"UNDER_REVIEW",userId,c.getVerificationReason());}
   return repo.save(c);
 }
   @DeleteMapping("/{id}") @Transactional public ResponseEntity<Void> delete(@PathVariable Long id,@RequestHeader("X-User-Id") Long userId,@RequestHeader("X-User-Role") String role){
     Campaign c=campaign(id);requireOwnerOrAdmin(c,userId,role);repo.delete(c);return ResponseEntity.noContent().build();
   }
 @PostMapping("/{id}/launch") public Campaign launch(@PathVariable Long id,@RequestHeader("X-User-Id") Long userId,@RequestHeader("X-User-Role") String role){Campaign c=campaign(id);requireOwnerOrAdmin(c,userId,role);c.setStatus("ACTIVE");return repo.save(c);}
 @PostMapping("/{id}/close") public Campaign close(@PathVariable Long id,@RequestHeader("X-User-Id") Long userId,@RequestHeader("X-User-Role") String role){Campaign c=campaign(id);requireOwnerOrAdmin(c,userId,role);c.setStatus("COMPLETED");return repo.save(c);}

 public record EvidenceInput(String category,String description,String referenceUrl,Boolean confidential){}
 public record VerificationSubmission(List<EvidenceInput> evidence){}
 @PostMapping("/{id}/verification-submission") @Transactional public Campaign submitForVerification(@PathVariable Long id,@RequestBody(required=false) VerificationSubmission submission,@RequestHeader("X-User-Id") Long userId,@RequestHeader("X-User-Role") String role){
   Campaign c=campaign(id); requireOwnerOrAdmin(c,userId,role);
   if(c.getVerificationStatus().equals("VERIFIED"))throw new ResponseStatusException(HttpStatus.CONFLICT,"Campaign is already verified");
   if(submission!=null&&submission.evidence()!=null)for(EvidenceInput input:submission.evidence()){
     if(input.category()==null||input.category().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Evidence category is required");
     if(input.referenceUrl()!=null&&!input.referenceUrl().isBlank())try{URI uri=URI.create(input.referenceUrl());if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getHost()==null)throw new IllegalArgumentException();}catch(Exception ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Evidence references must be valid HTTPS URLs");}
     CampaignEvidence ev=new CampaignEvidence();ev.setCampaignId(id);ev.setSubmittedBy(userId);ev.setCategory(input.category().trim());ev.setDescription(input.description());ev.setReferenceUrl(input.referenceUrl());ev.setConfidential(input.confidential()==null||input.confidential());evidenceRepo.save(ev);
   }
   c.setVerificationStatus("PENDING_REVIEW");c.setVerificationReason(null);recordHistory(c,"PENDING_REVIEW",userId,"Creator submitted campaign for review");return repo.save(c);
 }
 @GetMapping("/{id}/evidence") public List<Map<String,Object>> publicEvidence(@PathVariable Long id){
   campaign(id);return evidenceRepo.findByCampaignIdOrderBySubmittedAtDesc(id).stream().map(e->Map.<String,Object>of("category",e.getCategory(),"submittedAt",e.getSubmittedAt())).toList();
 }
 @GetMapping("/{id}/verification-evidence") public List<CampaignEvidence> privateEvidence(@PathVariable Long id,@RequestHeader("X-User-Id") Long userId,@RequestHeader("X-User-Role") String role){
   Campaign c=campaign(id);requireOwnerOrAdmin(c,userId,role);return evidenceRepo.findByCampaignIdOrderBySubmittedAtDesc(id);
 }
 @GetMapping("/admin/verification") public List<Campaign> verificationQueue(@RequestHeader("X-User-Role") String role){requireAdmin(role);return repo.findByVerificationStatusOrderByCreatedDateAsc("PENDING_REVIEW");}
 @GetMapping("/admin/evidence") public List<CampaignEvidence> evidenceQueue(@RequestHeader("X-User-Role") String role){requireAdmin(role);return evidenceRepo.findAll().stream().filter(e->e.getReviewStatus().equals("SUBMITTED")).toList();}
 public record EvidenceDecision(String status,String note){}
 @PostMapping("/admin/evidence/{evidenceId}/decision") public CampaignEvidence reviewEvidence(@PathVariable Long evidenceId,@RequestBody EvidenceDecision decision,@RequestHeader("X-User-Id") Long reviewer,@RequestHeader("X-User-Role") String role){
   requireAdmin(role);String status=decision.status()==null?"":decision.status().toUpperCase(Locale.ROOT);if(!Set.of("ACCEPTED","REJECTED","NEEDS_MORE_INFO").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid evidence review decision");
   CampaignEvidence e=evidenceRepo.findById(evidenceId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));e.setReviewStatus(status);e.setReviewedBy(reviewer);e.setReviewedAt(LocalDateTime.now());e.setReviewNote(decision.note());return evidenceRepo.save(e);
 }
 public record VerificationDecision(String status,String reason){}
 @PostMapping("/admin/{id}/verification-decision") @Transactional public Campaign reviewVerification(@PathVariable Long id,@RequestBody VerificationDecision decision,@RequestHeader("X-User-Id") Long reviewer,@RequestHeader("X-User-Role") String role){
   requireAdmin(role);String status=decision.status()==null?"":decision.status().toUpperCase(Locale.ROOT);
   if(!Set.of("VERIFIED","REJECTED","UNDER_REVIEW").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Decision must be VERIFIED, REJECTED, or UNDER_REVIEW");
   if(status.equals("REJECTED")&&(decision.reason()==null||decision.reason().isBlank()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"A rejection reason is required");
   Campaign c=campaign(id);
   if(status.equals("VERIFIED")){
     boolean complete=c.getTitle()!=null&&!c.getTitle().isBlank()&&c.getDescription()!=null&&!c.getDescription().isBlank()&&c.getTargetAmount()>0&&c.getEndDate()!=null;
     if(!complete)throw new ResponseStatusException(HttpStatus.CONFLICT,"Complete campaign information is required before verification");
   }
   c.setVerificationStatus(status);c.setVerificationReviewerId(reviewer);c.setVerificationReviewedAt(LocalDateTime.now());c.setVerificationReason(decision.reason());
   if(status.equals("VERIFIED")){c.setVerifiedTitle(c.getTitle());c.setVerifiedDescription(c.getDescription());c.setVerifiedTargetAmount(c.getTargetAmount());}
   recordHistory(c,status,reviewer,decision.reason());return repo.save(c);
 }
 @GetMapping("/{id}/verification-history") public List<CampaignVerificationHistory> verificationHistory(@PathVariable Long id){campaign(id);return historyRepo.findByCampaignIdOrderByCreatedAtDesc(id);}

 public record ReportInput(String reason,String details){}
 @PostMapping("/{id}/reports") public CampaignReport report(@PathVariable Long id,@RequestBody ReportInput input,@RequestHeader("X-User-Id") Long reporter){
   campaign(id);if(input.reason()==null||input.reason().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Report reason is required");
   CampaignReport report=new CampaignReport();report.setCampaignId(id);report.setReporterId(reporter);report.setReason(input.reason().trim());report.setDetails(input.details());return reportRepo.save(report);
 }
 @GetMapping("/reports/mine") public List<CampaignReport> myReports(@RequestHeader("X-User-Id") Long userId){return reportRepo.findByReporterIdOrderByCreatedAtDesc(userId);}
 @GetMapping("/admin/reports") public List<CampaignReport> reportQueue(@RequestHeader("X-User-Role") String role,@RequestParam(defaultValue="OPEN") String status){requireAdmin(role);return reportRepo.findByStatusOrderByCreatedAtAsc(status.toUpperCase(Locale.ROOT));}
 public record ReportDecision(String status,String reason,Boolean confirmedFraud,String fraudEvidence){}
 @PostMapping("/admin/reports/{reportId}/decision") @Transactional public CampaignReport reviewReport(@PathVariable Long reportId,@RequestBody ReportDecision decision,@RequestHeader("X-User-Id") Long moderator,@RequestHeader("X-User-Role") String role){
   requireAdmin(role);CampaignReport r=reportRepo.findById(reportId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));String status=decision.status()==null?"":decision.status().toUpperCase(Locale.ROOT);
   if(!Set.of("UNDER_REVIEW","RESOLVED","DISMISSED").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid report decision");
   r.setStatus(status);r.setModeratorId(moderator);r.setModeratedAt(LocalDateTime.now());r.setModerationReason(decision.reason());
   if(Boolean.TRUE.equals(decision.confirmedFraud())){if(!status.equals("RESOLVED")||decision.reason()==null||decision.reason().isBlank()||decision.fraudEvidence()==null||decision.fraudEvidence().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Confirmed fraud requires a resolved report, moderation reason, and recorded evidence");Campaign c=campaign(r.getCampaignId());c.setFraudConfirmed(true);c.setFraudConfirmedBy(moderator);c.setFraudConfirmedAt(LocalDateTime.now());c.setFraudEvidence(decision.fraudEvidence());repo.save(c);}
   return reportRepo.save(r);
 }
 @GetMapping("/{id}/trust") public Map<String,Object> trust(@PathVariable Long id){
   Campaign c=campaign(id);List<CampaignEvidence> evidence=evidenceRepo.findByCampaignIdOrderBySubmittedAtDesc(id);List<CampaignUpdate> updates=updateRepo.findByCampaignIdOrderByCreatedAtDesc(id);
   boolean openReports=java.util.stream.Stream.concat(reportRepo.findByStatusOrderByCreatedAtAsc("OPEN").stream(),reportRepo.findByStatusOrderByCreatedAtAsc("UNDER_REVIEW").stream()).anyMatch(r->r.getCampaignId().equals(id));
   List<String> indicators=new ArrayList<>();if(c.getTitle()==null||c.getTitle().isBlank()||c.getDescription()==null||c.getDescription().isBlank()||c.getTargetAmount()<=0||c.getEndDate()==null)indicators.add("Some campaign details are missing.");
   if(c.getVerificationStatus().equals("UNVERIFIED"))indicators.add("Campaign verification has not been completed.");
   if(c.getVerificationStatus().equals("PENDING_REVIEW"))indicators.add("Campaign verification is awaiting administrator review.");
   if(evidence.isEmpty())indicators.add("No supporting evidence has been submitted.");
   else if(evidence.stream().noneMatch(e->e.getReviewStatus().equals("ACCEPTED")))indicators.add("No submitted evidence has been accepted; additional evidence may be needed.");
   if(evidence.stream().anyMatch(e->e.getReviewStatus().equals("NEEDS_MORE_INFO")))indicators.add("An administrator requested more information for submitted evidence.");
   if(c.getVerificationStatus().equals("VERIFIED"))indicators.add("An administrator reviewed and approved this campaign; verification is not a guarantee against fraud.");
   if(c.getVerificationStatus().equals("REJECTED")&&c.getVerificationReason()!=null&&!c.getVerificationReason().isBlank())indicators.add("The administrator recorded this reason: "+c.getVerificationReason());
   if(openReports)indicators.add("One or more reports are awaiting investigation; a report is not a finding of fraud.");
   if(updates.isEmpty())indicators.add("No campaign progress updates have been posted yet.");
   if(c.getVerificationStatus().equals("UNDER_REVIEW"))indicators.add("An administrator review is required.");
   if(c.isFraudConfirmed())indicators.add("An administrator recorded a confirmed fraud finding; see moderation decision record.");
   Map<String,Object> result=new LinkedHashMap<>();result.put("verificationStatus",c.getVerificationStatus());result.put("verificationReason",Objects.toString(c.getVerificationReason(),""));result.put("creatorIdentityStatus","NOT_INDEPENDENTLY_VERIFIED");result.put("indicators",indicators);
   result.put("evidenceCategories",evidence.stream().map(CampaignEvidence::getCategory).distinct().toList());result.put("acceptedEvidenceCategories",evidence.stream().filter(e->e.getReviewStatus().equals("ACCEPTED")).map(CampaignEvidence::getCategory).distinct().toList());result.put("verificationHistory",historyRepo.findByCampaignIdOrderByCreatedAtDesc(id));
   result.put("updates",updates);result.put("reportsAwaitingInvestigation",openReports);result.put("fraudConfirmed",c.isFraudConfirmed());result.put("goal",c.getTargetAmount());result.put("raised",c.getCurrentAmount());result.put("deadline",Objects.toString(c.getEndDate(),""));return result;
 }
 public record UpdateInput(String title,String message,String evidenceSummary){}
 @PostMapping("/{id}/updates") public CampaignUpdate postUpdate(@PathVariable Long id,@RequestBody UpdateInput input,@RequestHeader("X-User-Id") Long author,@RequestHeader("X-User-Role") String role){
   Campaign c=campaign(id);requireOwnerOrAdmin(c,author,role);if(input.title()==null||input.title().isBlank()||input.message()==null||input.message().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Update title and message are required");
   CampaignUpdate u=new CampaignUpdate();u.setCampaignId(id);u.setCreatedBy(author);u.setTitle(input.title().trim());u.setMessage(input.message().trim());u.setEvidenceSummary(input.evidenceSummary());return updateRepo.save(u);
 }
 @GetMapping("/{id}/updates") public List<CampaignUpdate> updates(@PathVariable Long id){campaign(id);return updateRepo.findByCampaignIdOrderByCreatedAtDesc(id);}

 @PostMapping("/{id}/contribution") public Campaign applyContribution(@PathVariable Long id,@RequestBody Map<String,Object> body){
   Campaign c=campaign(id);double amount=((Number)body.get("amount")).doubleValue();c.setCurrentAmount(c.getCurrentAmount()+amount);c.setBackersCount(c.getBackersCount()+1);Campaign saved=repo.save(c);
   ws.convertAndSend("/topic/campaign/"+id,new CampaignEvents("CONTRIBUTION_SUCCESS",id,body.get("contributionId")==null?null:((Number)body.get("contributionId")).longValue(),amount,saved.getCurrentAmount(),saved.getBackersCount(),String.valueOf(body.getOrDefault("backerName","Backer"))));return saved;
 }
 private Campaign campaign(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Campaign not found"));}
 private void requireOwnerOrAdmin(Campaign c,Long userId,String role){if(!isAdmin(role)&&!Objects.equals(c.getCreatorId(),userId))throw forbidden();}
 private boolean isAdmin(String role){return "ADMIN".equals(role);}
 private void requireAdmin(String role){if(!isAdmin(role))throw forbidden();}
 private ResponseStatusException forbidden(){return new ResponseStatusException(HttpStatus.FORBIDDEN,"Insufficient permissions");}
 private void recordHistory(Campaign c,String status,Long reviewer,String reason){CampaignVerificationHistory h=new CampaignVerificationHistory();h.setCampaignId(c.getId());h.setStatus(status);h.setReviewerId(reviewer);h.setReason(reason);historyRepo.save(h);}
}
