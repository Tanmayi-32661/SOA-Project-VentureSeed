package com.ventureseed.campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CampaignReportRepository extends JpaRepository<CampaignReport,Long>{ List<CampaignReport> findByStatusOrderByCreatedAtAsc(String status); List<CampaignReport> findByReporterIdOrderByCreatedAtDesc(Long reporterId); }
