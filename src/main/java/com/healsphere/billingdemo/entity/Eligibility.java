package com.healsphere.billingdemo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "demo_eligibility")
public class Eligibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_mr_no", nullable = false)
    private String patientMrNo;

    @Column(name = "payer_name")
    private String payerName;

    @Column(name = "member_id")
    private String memberId;

    @Column(name = "coverage_status")
    private String coverageStatus;

    @Column(name = "copay")
    private Double copay;

    @Column(name = "deductible_remaining")
    private Double deductibleRemaining;

    @Column(name = "coinsurance")
    private Double coinsurance;

    @Column(name = "raw_response", columnDefinition = "json")
    private String rawResponse;

    @Column(name = "checked_at")
    private LocalDateTime checkedAt;

    public Long getId() {
        return id;
    }

    public String getPatientMrNo() {
        return patientMrNo;
    }

    public void setPatientMrNo(String patientMrNo) {
        this.patientMrNo = patientMrNo;
    }

    public String getPayerName() {
        return payerName;
    }

    public void setPayerName(String payerName) {
        this.payerName = payerName;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getCoverageStatus() {
        return coverageStatus;
    }

    public void setCoverageStatus(String coverageStatus) {
        this.coverageStatus = coverageStatus;
    }

    public Double getCopay() {
        return copay;
    }

    public void setCopay(Double copay) {
        this.copay = copay;
    }

    public Double getDeductibleRemaining() {
        return deductibleRemaining;
    }

    public void setDeductibleRemaining(Double deductibleRemaining) {
        this.deductibleRemaining = deductibleRemaining;
    }

    public Double getCoinsurance() {
        return coinsurance;
    }

    public void setCoinsurance(Double coinsurance) {
        this.coinsurance = coinsurance;
    }

    public String getRawResponse() {
        return rawResponse;
    }

    public void setRawResponse(String rawResponse) {
        this.rawResponse = rawResponse;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(LocalDateTime checkedAt) {
        this.checkedAt = checkedAt;
    }
}