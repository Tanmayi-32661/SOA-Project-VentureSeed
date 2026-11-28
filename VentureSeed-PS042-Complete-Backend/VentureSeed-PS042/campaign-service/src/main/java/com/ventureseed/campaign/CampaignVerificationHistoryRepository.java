package com.ventureseed.campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CampaignVerificationHistoryRepository extends JpaRepository<CampaignVerificationHistory,Long>{ List<CampaignVerificationHistory> findByCampaignIdOrderByCreatedAtDesc(Long campaignId); }
