package com.healsphere.billingdemo.dto;

public class PaymentRequest {

    private Long claimId;
    private String paymentType; // INSURANCE / PATIENT
    private Double amount;
	public Long getClaimId() {
		return claimId;
	}
	public void setClaimId(Long claimId) {
		this.claimId = claimId;
	}
	public String getPaymentType() {
		return paymentType;
	}
	public void setPaymentType(String paymentType) {
		this.paymentType = paymentType;
	}
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}

   
}