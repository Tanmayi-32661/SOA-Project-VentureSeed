package com.ventureseed.campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CampaignRepository extends JpaRepository<Campaign,Long>{
 List<Campaign> findAllByOrderByCurrentAmountDesc();
 List<Campaign> findAllByOrderByCreatedDateDesc();
 List<Campaign> findByCreatorIdOrderByCreatedDateDesc(Long creatorId);
 List<Campaign> findByVerificationStatusOrderByCreatedDateAsc(String verificationStatus);
}
