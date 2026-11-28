package com.ventureseed.contribution;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="contributions")
public class Contribution {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long campaignId,userId,paymentId; private String backerName,paymentMethod,status; private double amount; private LocalDateTime createdDate;
 @PrePersist void p(){createdDate=LocalDateTime.now();}
 public Long getId(){return id;} public Long getCampaignId(){return campaignId;} public void setCampaignId(Long x){campaignId=x;}
 public Long getUserId(){return userId;} public void setUserId(Long x){userId=x;}
 public Long getPaymentId(){return paymentId;} public void setPaymentId(Long x){paymentId=x;}
 public String getBackerName(){return backerName;} public void setBackerName(String x){backerName=x;}
 public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String x){paymentMethod=x;}
 public String getStatus(){return status;} public void setStatus(String x){status=x;}
 public double getAmount(){return amount;} public void setAmount(double x){amount=x;}
 public LocalDateTime getCreatedDate(){return createdDate;}
}
