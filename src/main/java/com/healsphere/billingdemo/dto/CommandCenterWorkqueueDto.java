package com.healsphere.billingdemo.dto;

public class CommandCenterWorkqueueDto {

    private Long claimId;
    private String claimNumber;
    private String patientMrNo;
    private String patientName;
    private String payor;
    private Double amount;
    private String status;
    private String exceptionReason;
    private String nextBestAction;
    private String owner;
    private String aging;
    private String scenario;
    private Integer confidence;

    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }

    public String getClaimNumber() { return claimNumber; }
    public void setClaimNumber(String claimNumber) { this.claimNumber = claimNumber; }

    public String getPatientMrNo() { return patientMrNo; }
    public void setPatientMrNo(String patientMrNo) { this.patientMrNo = patientMrNo; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPayor() { return payor; }
    public void setPayor(String payor) { this.payor = payor; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getExceptionReason() { return exceptionReason; }
    public void setExceptionReason(String exceptionReason) { this.exceptionReason = exceptionReason; }

    public String getNextBestAction() { return nextBestAction; }
    public void setNextBestAction(String nextBestAction) { this.nextBestAction = nextBestAction; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }

    public String getAging() { return aging; }
    public void setAging(String aging) { this.aging = aging; }

    public String getScenario() { return scenario; }
    public void setScenario(String scenario) { this.scenario = scenario; }

    public Integer getConfidence() { return confidence; }
    public void setConfidence(Integer confidence) { this.confidence = confidence; }
}