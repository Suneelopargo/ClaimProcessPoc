package com.healsphere.billingdemo.dto;

import java.util.List;


public class StakeholderNotificationRequest {

    private String claimId;
    private String patientName;
    private String payerName;

    private String stakeholderName;
    private String stakeholderRole;
    private String stakeholderEmail;
    private String stakeholderMobile;

    public String getClaimId() {
		return claimId;
	}

	public void setClaimId(String claimId) {
		this.claimId = claimId;
	}

	public String getPatientName() {
		return patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}

	public String getPayerName() {
		return payerName;
	}

	public void setPayerName(String payerName) {
		this.payerName = payerName;
	}

	public String getStakeholderName() {
		return stakeholderName;
	}

	public void setStakeholderName(String stakeholderName) {
		this.stakeholderName = stakeholderName;
	}

	public String getStakeholderRole() {
		return stakeholderRole;
	}

	public void setStakeholderRole(String stakeholderRole) {
		this.stakeholderRole = stakeholderRole;
	}

	public String getStakeholderEmail() {
		return stakeholderEmail;
	}

	public void setStakeholderEmail(String stakeholderEmail) {
		this.stakeholderEmail = stakeholderEmail;
	}

	public String getStakeholderMobile() {
		return stakeholderMobile;
	}

	public void setStakeholderMobile(String stakeholderMobile) {
		this.stakeholderMobile = stakeholderMobile;
	}

	public List<String> getActionItems() {
		return actionItems;
	}

	public void setActionItems(List<String> actionItems) {
		this.actionItems = actionItems;
	}

	private List<String> actionItems;
}
