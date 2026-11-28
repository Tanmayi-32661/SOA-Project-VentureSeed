package com.ventureseed.payment;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="payments")
public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long userId,campaignId; private double amount; private String method,status,transactionRef; private LocalDateTime createdAt;
 @PrePersist void p(){createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public Long getUserId(){return userId;} public void setUserId(Long x){userId=x;}
 public Long getCampaignId(){return campaignId;} public void setCampaignId(Long x){campaignId=x;}
 public double getAmount(){return amount;} public void setAmount(double x){amount=x;}
 public String getMethod(){return method;} public void setMethod(String x){method=x;}
 public String getStatus(){return status;} public void setStatus(String x){status=x;}
 public String getTransactionRef(){return transactionRef;} public void setTransactionRef(String x){transactionRef=x;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
