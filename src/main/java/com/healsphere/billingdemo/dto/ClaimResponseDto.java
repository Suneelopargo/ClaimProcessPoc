package com.healsphere.billingdemo.dto;

public class ClaimResponseDto {

    private Long id;
    private String claimNumber;
    private Long encounterId;
    private String patientMrNo;
    private Double totalCharge;
    private String status;
    private String stediTransactionId;
    private String stediCorrelationId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClaimNumber() {
        return claimNumber;
    }

    public void setClaimNumber(String claimNumber) {
        this.claimNumber = claimNumber;
    }

    public Long getEncounterId() {
        return encounterId;
    }

    public void setEncounterId(Long encounterId) {
        this.encounterId = encounterId;
    }

    public String getPatientMrNo() {
        return patientMrNo;
    }

    public void setPatientMrNo(String patientMrNo) {
        this.patientMrNo = patientMrNo;
    }

    public Double getTotalCharge() {
        return totalCharge;
    }

    public void setTotalCharge(Double totalCharge) {
        this.totalCharge = totalCharge;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStediTransactionId() {
        return stediTransactionId;
    }

    public void setStediTransactionId(String stediTransactionId) {
        this.stediTransactionId = stediTransactionId;
    }

    public String getStediCorrelationId() {
        return stediCorrelationId;
    }

    public void setStediCorrelationId(String stediCorrelationId) {
        this.stediCorrelationId = stediCorrelationId;
    }
}