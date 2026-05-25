package com.healsphere.billingdemo.dto;

import java.util.List;

public class EncounterRequest {

    private String patientMrNo;
    private String patientName;
    private String visitType;
    private String providerName;
    private String serviceDate;

    private List<ChargeRequest> charges;

	public String getPatientMrNo() {
		return patientMrNo;
	}

	public void setPatientMrNo(String patientMrNo) {
		this.patientMrNo = patientMrNo;
	}

	public String getPatientName() {
		return patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}

	public String getVisitType() {
		return visitType;
	}

	public void setVisitType(String visitType) {
		this.visitType = visitType;
	}

	public String getProviderName() {
		return providerName;
	}

	public void setProviderName(String providerName) {
		this.providerName = providerName;
	}

	public String getServiceDate() {
		return serviceDate;
	}

	public void setServiceDate(String serviceDate) {
		this.serviceDate = serviceDate;
	}

	public List<ChargeRequest> getCharges() {
		return charges;
	}

	public void setCharges(List<ChargeRequest> charges) {
		this.charges = charges;
	}


    
}