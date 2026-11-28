package com.ventureseed.campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CampaignEvidenceRepository extends JpaRepository<CampaignEvidence,Long>{ List<CampaignEvidence> findByCampaignIdOrderBySubmittedAtDesc(Long campaignId); }
