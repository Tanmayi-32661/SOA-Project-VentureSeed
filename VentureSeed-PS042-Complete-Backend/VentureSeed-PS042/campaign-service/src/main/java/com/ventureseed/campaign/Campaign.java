package com.ventureseed.campaign;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity @Table(name="campaigns")
public class Campaign {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String title;
 @Column(length=1000) private String shortDescription;
 @Column(columnDefinition="TEXT") private String description;
 private String category, location, creatorName, imageUrl;
 @Column(nullable=false) private double targetAmount;
 @Column(nullable=false) private double currentAmount=0;
 @Column(nullable=false) private long backersCount=0;
 private double minimumContribution=100;
 private LocalDateTime startDate, endDate, createdDate;
 @Column(nullable=false) private String status="DRAFT";
 private Long creatorId;
 @Column(nullable=false,columnDefinition="varchar(30) default 'UNVERIFIED'") private String verificationStatus="UNVERIFIED";
 private Long verificationReviewerId; private LocalDateTime verificationReviewedAt; private String verificationReason;
 @Column(nullable=false,columnDefinition="boolean default false") private boolean fraudConfirmed=false;
 private Long fraudConfirmedBy; private LocalDateTime fraudConfirmedAt;
 @JsonIgnore @Column(length=3000) private String fraudEvidence;
 @JsonIgnore private String verifiedTitle;
 @JsonIgnore @Column(columnDefinition="TEXT") private String verifiedDescription;
 @JsonIgnore private Double verifiedTargetAmount;

 @PrePersist void pre(){if(createdDate==null)createdDate=LocalDateTime.now(); if(startDate==null)startDate=LocalDateTime.now();}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getShortDescription(){return shortDescription;} public void setShortDescription(String v){shortDescription=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public String getLocation(){return location;} public void setLocation(String v){location=v;}
 public String getCreatorName(){return creatorName;} public void setCreatorName(String v){creatorName=v;}
 public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;}
 public double getTargetAmount(){return targetAmount;} public void setTargetAmount(double v){targetAmount=v;}
 public double getCurrentAmount(){return currentAmount;} public void setCurrentAmount(double v){currentAmount=v;}
 public long getBackersCount(){return backersCount;} public void setBackersCount(long v){backersCount=v;}
 public double getMinimumContribution(){return minimumContribution;} public void setMinimumContribution(double v){minimumContribution=v;}
 public LocalDateTime getStartDate(){return startDate;} public void setStartDate(LocalDateTime v){startDate=v;}
 public LocalDateTime getEndDate(){return endDate;} public void setEndDate(LocalDateTime v){endDate=v;}
 public LocalDateTime getCreatedDate(){return createdDate;} public void setCreatedDate(LocalDateTime v){createdDate=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Long getCreatorId(){return creatorId;} public void setCreatorId(Long v){creatorId=v;}
 public String getVerificationStatus(){return verificationStatus;} public void setVerificationStatus(String v){verificationStatus=v;}
 public Long getVerificationReviewerId(){return verificationReviewerId;} public void setVerificationReviewerId(Long v){verificationReviewerId=v;}
 public LocalDateTime getVerificationReviewedAt(){return verificationReviewedAt;} public void setVerificationReviewedAt(LocalDateTime v){verificationReviewedAt=v;}
 public String getVerificationReason(){return verificationReason;} public void setVerificationReason(String v){verificationReason=v;}
 public boolean isFraudConfirmed(){return fraudConfirmed;} public void setFraudConfirmed(boolean v){fraudConfirmed=v;}
 public Long getFraudConfirmedBy(){return fraudConfirmedBy;} public void setFraudConfirmedBy(Long v){fraudConfirmedBy=v;}
 public LocalDateTime getFraudConfirmedAt(){return fraudConfirmedAt;} public void setFraudConfirmedAt(LocalDateTime v){fraudConfirmedAt=v;}
 public String getFraudEvidence(){return fraudEvidence;} public void setFraudEvidence(String v){fraudEvidence=v;}
 public String getVerifiedTitle(){return verifiedTitle;} public void setVerifiedTitle(String v){verifiedTitle=v;}
 public String getVerifiedDescription(){return verifiedDescription;} public void setVerifiedDescription(String v){verifiedDescription=v;}
 public Double getVerifiedTargetAmount(){return verifiedTargetAmount;} public void setVerifiedTargetAmount(Double v){verifiedTargetAmount=v;}
}
