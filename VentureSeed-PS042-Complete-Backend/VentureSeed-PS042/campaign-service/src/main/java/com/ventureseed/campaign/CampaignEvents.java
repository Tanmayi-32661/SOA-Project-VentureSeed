package com.ventureseed.campaign;
public record CampaignEvents(String type, Long campaignId, Long contributionId, double amount,
                             double currentAmount, long backersCount, String backerName){}
