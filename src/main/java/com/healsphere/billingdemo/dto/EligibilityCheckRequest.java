package com.healsphere.billingdemo.dto;

public class EligibilityCheckRequest {

    private String mrNo;
    private String patientName;
    private String firstName;
    private String lastName;
    private String dob;
    private String gender;

    private String payerId;
    private String payerName;
    private String memberId;
    private String providerNpi;
    private String serviceTypeCode;
    private String coverageStatus;   // ACTIVE / INACTIVE
    private Double copay;
    private Double deductibleRemaining;
    private Double coinsurance;
    private Boolean useExternal;     // true = call external API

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

	public Boolean getUseExternal() {
		return useExternal;
	}

	public void setUseExternal(Boolean useExternal) {
		this.useExternal = useExternal;
	}

	public String getMrNo() {
        return mrNo;
    }

    public void setMrNo(String mrNo) {
        this.mrNo = mrNo;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPayerId() {
        return payerId;
    }

    public void setPayerId(String payerId) {
        this.payerId = payerId;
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

    public String getProviderNpi() {
        return providerNpi;
    }

    public void setProviderNpi(String providerNpi) {
        this.providerNpi = providerNpi;
    }

    public String getServiceTypeCode() {
        return serviceTypeCode;
    }

    public void setServiceTypeCode(String serviceTypeCode) {
        this.serviceTypeCode = serviceTypeCode;
    }
}