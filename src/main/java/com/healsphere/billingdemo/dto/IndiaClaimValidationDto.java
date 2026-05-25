package com.healsphere.billingdemo.dto;

import java.util.List;

public class IndiaClaimValidationDto {
    private String claimId;
    private Integer readinessScore;
    private String status;
    private List<String> passedRules;
    private List<String> failedRules;
    private List<String> recommendedActions;

    public String getClaimId() { return claimId; }
    public void setClaimId(String claimId) { this.claimId = claimId; }

    public Integer getReadinessScore() { return readinessScore; }
    public void setReadinessScore(Integer readinessScore) { this.readinessScore = readinessScore; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getPassedRules() { return passedRules; }
    public void setPassedRules(List<String> passedRules) { this.passedRules = passedRules; }

    public List<String> getFailedRules() { return failedRules; }
    public void setFailedRules(List<String> failedRules) { this.failedRules = failedRules; }

    public List<String> getRecommendedActions() { return recommendedActions; }
    public void setRecommendedActions(List<String> recommendedActions) { this.recommendedActions = recommendedActions; }
}