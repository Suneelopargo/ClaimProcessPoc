package com.healsphere.billingdemo.service;

import com.healsphere.billingdemo.dto.EligibilityCheckRequest;
import com.healsphere.billingdemo.dto.EligibilityResponseDto;
import org.springframework.stereotype.Component;

@Component
public class DemoInsuranceEngine {

    public EligibilityResponseDto evaluate(EligibilityCheckRequest request) {
        EligibilityResponseDto response = new EligibilityResponseDto();

        response.setMrNo(request.getMrNo());
        response.setPatientName(request.getPatientName());
        response.setPayerId(defaultValue(request.getPayerId(), "DEMO-PAYER-001"));
        response.setPayerName(defaultValue(request.getPayerName(), "Aetna Demo Plan"));
        response.setMemberId(defaultValue(request.getMemberId(), "MEM-" + safeMrNo(request.getMrNo())));
        response.setPlanStartDate("2026-01-01");
        response.setPlanEndDate(null);
        response.setSource("demo-engine");

        String mrNo = safeMrNo(request.getMrNo());

        if (mrNo.endsWith("57")) {
            response.setCoverageStatus("ACTIVE");
            response.setCopay(30.00);
            response.setDeductibleRemaining(500.00);
            response.setCoinsurance(20.00);
            response.setMessage("Active coverage for office visit");
        } else if (mrNo.endsWith("58")) {
            response.setCoverageStatus("ACTIVE");
            response.setCopay(0.00);
            response.setDeductibleRemaining(1200.00);
            response.setCoinsurance(30.00);
            response.setMessage("High deductible health plan");
        } else if (mrNo.endsWith("59")) {
            response.setCoverageStatus("INACTIVE");
            response.setCopay(0.00);
            response.setDeductibleRemaining(0.00);
            response.setCoinsurance(0.00);
            response.setMessage("Coverage inactive - collect self-pay or update insurance");
        } else {
            response.setCoverageStatus("ACTIVE");
            response.setCopay(25.00);
            response.setDeductibleRemaining(750.00);
            response.setCoinsurance(20.00);
            response.setMessage("Active coverage returned by demo engine");
        }

        response.setRawResponse("{\"mode\":\"demo-engine\"}");
        return response;
    }

    private String defaultValue(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }

    private String safeMrNo(String value) {
        return value == null ? "UNKNOWN" : value;
    }
}