package com.ventureseed.campaign;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="campaign_reports")
public class CampaignReport {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long campaignId,reporterId;
 @Column(nullable=false) private String reason;
 @Column(length=3000) private String details;
 @Column(nullable=false) private String status="OPEN";
 private Long moderatorId; private LocalDateTime moderatedAt;
 @Column(length=2000) private String moderationReason;
 @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public Long getCampaignId(){return campaignId;} public void setCampaignId(Long x){campaignId=x;}
 public Long getReporterId(){return reporterId;} public void setReporterId(Long x){reporterId=x;}
 public String getReason(){return reason;} public void setReason(String x){reason=x;}
 public String getDetails(){return details;} public void setDetails(String x){details=x;}
 public String getStatus(){return status;} public void setStatus(String x){status=x;}
 public Long getModeratorId(){return moderatorId;} public void setModeratorId(Long x){moderatorId=x;}
 public LocalDateTime getModeratedAt(){return moderatedAt;} public void setModeratedAt(LocalDateTime x){moderatedAt=x;}
 public String getModerationReason(){return moderationReason;} public void setModerationReason(String x){moderationReason=x;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
