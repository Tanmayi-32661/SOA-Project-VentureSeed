package com.ventureseed.contribution;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ContributionRepository extends JpaRepository<Contribution,Long>{
 List<Contribution> findTop20ByCampaignIdAndStatusOrderByCreatedDateDesc(Long campaignId,String status);
 List<Contribution> findByUserIdOrderByCreatedDateDesc(Long userId);
}
