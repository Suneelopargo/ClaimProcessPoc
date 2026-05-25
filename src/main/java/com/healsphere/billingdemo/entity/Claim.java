package com.healsphere.billingdemo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "demo_claim")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "encounter_id", nullable = false)
    private Long encounterId;

    @Column(name = "claim_number")
    private String claimNumber;

    @Column(name = "patient_mr_no", nullable = false)
    private String patientMrNo;

    @Column(name = "total_charge")
    private Double totalCharge;

    @Column(name = "status")
    private String status;

    @Column(name = "stedi_transaction_id")
    private String stediTransactionId;

    @Column(name = "stedi_correlation_id")
    private String stediCorrelationId;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "coverage_status")
    private String coverageStatus; // ACTIVE / INACTIVE

    public Long getId() {
        return id;
    }

    public Long getEncounterId() {
        return encounterId;
    }

    public void setEncounterId(Long encounterId) {
        this.encounterId = encounterId;
    }

    public String getClaimNumber() {
        return claimNumber;
    }

    public void setClaimNumber(String claimNumber) {
        this.claimNumber = claimNumber;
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

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}