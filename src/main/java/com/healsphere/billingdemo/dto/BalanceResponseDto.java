package com.healsphere.billingdemo.dto;

public class BalanceResponseDto {

    private Long claimId;
    private Double totalCharge;
    private Double insurancePaid;
    private Double adjustments;
    private Double patientPaid;
    private Double patientDue;
	public Long getClaimId() {
		return claimId;
	}
	public void setClaimId(Long claimId) {
		this.claimId = claimId;
	}
	public Double getTotalCharge() {
		return totalCharge;
	}
	public void setTotalCharge(Double totalCharge) {
		this.totalCharge = totalCharge;
	}
	public Double getInsurancePaid() {
		return insurancePaid;
	}
	public void setInsurancePaid(Double insurancePaid) {
		this.insurancePaid = insurancePaid;
	}
	public Double getAdjustments() {
		return adjustments;
	}
	public void setAdjustments(Double adjustments) {
		this.adjustments = adjustments;
	}
	public Double getPatientPaid() {
		return patientPaid;
	}
	public void setPatientPaid(Double patientPaid) {
		this.patientPaid = patientPaid;
	}
	public Double getPatientDue() {
		return patientDue;
	}
	public void setPatientDue(Double patientDue) {
		this.patientDue = patientDue;
	}


}