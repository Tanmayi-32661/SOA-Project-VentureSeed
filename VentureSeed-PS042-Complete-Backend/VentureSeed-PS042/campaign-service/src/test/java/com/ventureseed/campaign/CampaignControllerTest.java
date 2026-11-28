package com.ventureseed.campaign;

import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CampaignControllerTest {
 @Test void newCampaignStartsUnverified(){assertEquals("UNVERIFIED",new Campaign().getVerificationStatus());}
 @Test void campaignCreatePinsOwnerAndDoesNotMarkVerified(){
  CampaignRepository campaigns=mock(CampaignRepository.class);Campaign c=new Campaign();c.setTitle("Seed");when(campaigns.save(any())).thenAnswer(i->i.getArgument(0));
  CampaignController controller=controller(campaigns,mock(CampaignEvidenceRepository.class),mock(CampaignVerificationHistoryRepository.class),mock(CampaignReportRepository.class),mock(CampaignUpdateRepository.class));
  Campaign saved=controller.create(c,17L,"CREATOR");assertEquals(17L,saved.getCreatorId());assertEquals("PENDING",saved.getStatus());assertEquals("UNVERIFIED",saved.getVerificationStatus());
 }
 @Test void creatorCannotApproveCampaign(){
  CampaignController controller=controller(mock(CampaignRepository.class),mock(CampaignEvidenceRepository.class),mock(CampaignVerificationHistoryRepository.class),mock(CampaignReportRepository.class),mock(CampaignUpdateRepository.class));
  assertEquals(403,assertThrows(ResponseStatusException.class,()->controller.reviewVerification(2L,new CampaignController.VerificationDecision("VERIFIED","looks good"),3L,"CREATOR")).getStatusCode().value());
 }
 @Test void verificationRejectsIncompleteCampaignDetails(){
  CampaignRepository campaigns=mock(CampaignRepository.class);Campaign c=new Campaign();c.setId(2L);c.setTitle("Seed");c.setTargetAmount(1000);c.setEndDate(LocalDateTime.now().plusDays(4));
  when(campaigns.findById(2L)).thenReturn(Optional.of(c));CampaignController controller=controller(campaigns,mock(CampaignEvidenceRepository.class),mock(CampaignVerificationHistoryRepository.class),mock(CampaignReportRepository.class),mock(CampaignUpdateRepository.class));
  assertEquals(409,assertThrows(ResponseStatusException.class,()->controller.reviewVerification(2L,new CampaignController.VerificationDecision("VERIFIED","reviewed"),1L,"ADMIN")).getStatusCode().value());
 }
 @Test void completeCampaignCanBeVerifiedWithoutSupportingEvidence(){
  CampaignRepository campaigns=mock(CampaignRepository.class);Campaign c=new Campaign();c.setId(2L);c.setTitle("Seed");c.setDescription("Details");c.setTargetAmount(1000);c.setEndDate(LocalDateTime.now().plusDays(4));
  when(campaigns.findById(2L)).thenReturn(Optional.of(c));when(campaigns.save(any())).thenAnswer(i->i.getArgument(0));
  CampaignEvidenceRepository evidence=mock(CampaignEvidenceRepository.class);
  CampaignController controller=controller(campaigns,evidence,mock(CampaignVerificationHistoryRepository.class),mock(CampaignReportRepository.class),mock(CampaignUpdateRepository.class));
  Campaign verified=controller.reviewVerification(2L,new CampaignController.VerificationDecision("VERIFIED","reviewed"),1L,"ADMIN");
  assertEquals("VERIFIED",verified.getVerificationStatus());verifyNoInteractions(evidence);
 }
 @Test void campaignOwnerCannotEditAnotherCreatorsCampaign(){
  CampaignRepository campaigns=mock(CampaignRepository.class);Campaign c=new Campaign();c.setId(2L);c.setCreatorId(7L);when(campaigns.findById(2L)).thenReturn(Optional.of(c));
  CampaignController controller=controller(campaigns,mock(CampaignEvidenceRepository.class),mock(CampaignVerificationHistoryRepository.class),mock(CampaignReportRepository.class),mock(CampaignUpdateRepository.class));
  assertEquals(403,assertThrows(ResponseStatusException.class,()->controller.update(2L,new Campaign(),8L,"CREATOR")).getStatusCode().value());
 }
 @Test void privateEvidenceIsNotVisibleToAnotherCreator(){
  CampaignRepository campaigns=mock(CampaignRepository.class);Campaign c=new Campaign();c.setId(2L);c.setCreatorId(7L);when(campaigns.findById(2L)).thenReturn(Optional.of(c));CampaignController controller=controller(campaigns,mock(CampaignEvidenceRepository.class),mock(CampaignVerificationHistoryRepository.class),mock(CampaignReportRepository.class),mock(CampaignUpdateRepository.class));
  assertEquals(403,assertThrows(ResponseStatusException.class,()->controller.privateEvidence(2L,8L,"CREATOR")).getStatusCode().value());
 }
 @Test void reportQueueIsAdministratorOnly(){CampaignController controller=controller(mock(CampaignRepository.class),mock(CampaignEvidenceRepository.class),mock(CampaignVerificationHistoryRepository.class),mock(CampaignReportRepository.class),mock(CampaignUpdateRepository.class));assertEquals(403,assertThrows(ResponseStatusException.class,()->controller.reportQueue("BACKER","OPEN")).getStatusCode().value());}
 private CampaignController controller(CampaignRepository c,CampaignEvidenceRepository e,CampaignVerificationHistoryRepository h,CampaignReportRepository r,CampaignUpdateRepository u){return new CampaignController(c,mock(SimpMessagingTemplate.class),e,h,r,u);}
}
