package com.healsphere.billingdemo.dto;

import java.util.List;

public class ClaimUpdateRequest {

    private String patientMrNo;
    private List<ChargeRequest> charges;
	public String getPatientMrNo() {
		return patientMrNo;
	}
	public void setPatientMrNo(String patientMrNo) {
		this.patientMrNo = patientMrNo;
	}
	public List<ChargeRequest> getCharges() {
		return charges;
	}
	public void setCharges(List<ChargeRequest> charges) {
		this.charges = charges;
	}

   
}