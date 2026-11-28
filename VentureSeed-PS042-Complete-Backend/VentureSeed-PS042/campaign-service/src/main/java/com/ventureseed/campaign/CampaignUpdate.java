package com.ventureseed.campaign;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="campaign_updates")
public class CampaignUpdate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long campaignId,createdBy;
 @Column(nullable=false,length=200) private String title;
 @Column(nullable=false,length=3000) private String message;
 @Column(length=1000) private String evidenceSummary;
 @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public Long getCampaignId(){return campaignId;} public void setCampaignId(Long x){campaignId=x;}
 public Long getCreatedBy(){return createdBy;} public void setCreatedBy(Long x){createdBy=x;}
 public String getTitle(){return title;} public void setTitle(String x){title=x;}
 public String getMessage(){return message;} public void setMessage(String x){message=x;}
 public String getEvidenceSummary(){return evidenceSummary;} public void setEvidenceSummary(String x){evidenceSummary=x;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
