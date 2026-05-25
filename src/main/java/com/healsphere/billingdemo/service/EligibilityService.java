package com.healsphere.billingdemo.service;

import com.healsphere.billingdemo.dto.EligibilityCheckRequest;
import com.healsphere.billingdemo.dto.EligibilityResponseDto;
import com.healsphere.billingdemo.entity.Eligibility;
import com.healsphere.billingdemo.integration.stedi.StediEligibilityClient;
import com.healsphere.billingdemo.repository.EligibilityRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EligibilityService {

    private final DemoInsuranceEngine demoInsuranceEngine;
    private final StediEligibilityClient stediEligibilityClient;
    private final EligibilityRepository eligibilityRepository;

    @Value("${stedi.enabled:false}")
    private boolean stediEnabled;

    public EligibilityService(DemoInsuranceEngine demoInsuranceEngine,
                              StediEligibilityClient stediEligibilityClient,
                              EligibilityRepository eligibilityRepository) {
        this.demoInsuranceEngine = demoInsuranceEngine;
        this.stediEligibilityClient = stediEligibilityClient;
        this.eligibilityRepository = eligibilityRepository;
    }

    public EligibilityResponseDto checkEligibility(EligibilityCheckRequest request) {

        normalize(request);

        EligibilityResponseDto response = null;

        // 🔵 Step 1: External API (optional)
        if (Boolean.TRUE.equals(request.getUseExternal())) {
            response = stediEligibilityClient.checkEligibility(request);
        }

        // 🟡 Step 2: Demo Engine fallback
        if (response == null) {
            response = demoInsuranceEngine.evaluate(request);
        }

        // 🟢 Step 3: Apply UI overrides (MOST IMPORTANT)
        applyOverrides(response, request);

        // 💾 Step 4: Save
        saveEligibility(response);

        return response;
    }

    private void saveEligibility(EligibilityResponseDto dto) {
        Eligibility entity = new Eligibility();
        entity.setPatientMrNo(dto.getMrNo());
        entity.setPayerName(dto.getPayerName());
        entity.setMemberId(dto.getMemberId());
        entity.setCoverageStatus(dto.getCoverageStatus());
        entity.setCopay(dto.getCopay());
        entity.setDeductibleRemaining(dto.getDeductibleRemaining());
        entity.setCoinsurance(dto.getCoinsurance());
        entity.setRawResponse(dto.getRawResponse());
        entity.setCheckedAt(LocalDateTime.now());
        System.out.println("ELigibility status set to: "+dto.getCoverageStatus());

        eligibilityRepository.save(entity);
    }

    private void normalize(EligibilityCheckRequest request) {
        if (isBlank(request.getPayerId())) {
            request.setPayerId("MOCKPAYER");
        }
        if (isBlank(request.getPayerName())) {
            request.setPayerName("Demo Health Plan");
        }
        if (isBlank(request.getMemberId())) {
            request.setMemberId("MEM-" + defaultValue(request.getMrNo(), "UNKNOWN"));
        }
        if (isBlank(request.getProviderNpi())) {
            request.setProviderNpi("1234567893");
        }
        if (isBlank(request.getServiceTypeCode())) {
            request.setServiceTypeCode("30");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String defaultValue(String value, String fallback) {
        return isBlank(value) ? fallback : value;
    }
    
    public EligibilityResponseDto checkEligibilityWithStedi(EligibilityCheckRequest request) {

        normalize(request);

        EligibilityResponseDto stediResponse =
                stediEligibilityClient.checkEligibility(request);

        if (stediResponse == null) {
            throw new RuntimeException("Stedi eligibility call failed");
        }

        // Save response
        saveEligibility(stediResponse);

        return stediResponse;
    }
    private void applyOverrides(EligibilityResponseDto response, EligibilityCheckRequest request) {

        if (request.getCoverageStatus() != null) {
            response.setCoverageStatus(request.getCoverageStatus());
        }

        if (request.getCopay() != null) {
            response.setCopay(request.getCopay());
        }

        if (request.getDeductibleRemaining() != null) {
            response.setDeductibleRemaining(request.getDeductibleRemaining());
        }

        if (request.getCoinsurance() != null) {
            response.setCoinsurance(request.getCoinsurance());
        }
    }
}