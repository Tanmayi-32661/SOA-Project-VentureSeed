package com.ventureseed.campaign;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="campaign_verification_history")
public class CampaignVerificationHistory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long campaignId;
 @Column(nullable=false) private String status;
 private Long reviewerId;
 @Column(length=2000) private String reason;
 @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public Long getCampaignId(){return campaignId;} public void setCampaignId(Long x){campaignId=x;}
 public String getStatus(){return status;} public void setStatus(String x){status=x;}
 public Long getReviewerId(){return reviewerId;} public void setReviewerId(Long x){reviewerId=x;}
 public String getReason(){return reason;} public void setReason(String x){reason=x;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
