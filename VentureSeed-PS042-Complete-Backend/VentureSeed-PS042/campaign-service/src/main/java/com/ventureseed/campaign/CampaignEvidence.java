package com.ventureseed.campaign;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="campaign_evidence")
public class CampaignEvidence {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long campaignId;
 @Column(nullable=false) private Long submittedBy;
 @Column(nullable=false) private String category;
 @Column(length=2000) private String description;
 @Column(length=2000) private String referenceUrl;
 @Column(nullable=false) private boolean confidential=true;
 @Column(nullable=false) private LocalDateTime submittedAt=LocalDateTime.now();
 @Column(nullable=false) private String reviewStatus="SUBMITTED";
 private Long reviewedBy; private LocalDateTime reviewedAt;
 @Column(length=2000) private String reviewNote;
 public Long getId(){return id;} public Long getCampaignId(){return campaignId;} public void setCampaignId(Long x){campaignId=x;}
 public Long getSubmittedBy(){return submittedBy;} public void setSubmittedBy(Long x){submittedBy=x;}
 public String getCategory(){return category;} public void setCategory(String x){category=x;}
 public String getDescription(){return description;} public void setDescription(String x){description=x;}
 public String getReferenceUrl(){return referenceUrl;} public void setReferenceUrl(String x){referenceUrl=x;}
 public boolean isConfidential(){return confidential;} public void setConfidential(boolean x){confidential=x;}
 public LocalDateTime getSubmittedAt(){return submittedAt;}
 public String getReviewStatus(){return reviewStatus;} public void setReviewStatus(String x){reviewStatus=x;}
 public Long getReviewedBy(){return reviewedBy;} public void setReviewedBy(Long x){reviewedBy=x;}
 public LocalDateTime getReviewedAt(){return reviewedAt;} public void setReviewedAt(LocalDateTime x){reviewedAt=x;}
 public String getReviewNote(){return reviewNote;} public void setReviewNote(String x){reviewNote=x;}
}
