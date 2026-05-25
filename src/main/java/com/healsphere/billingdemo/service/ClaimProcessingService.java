package com.healsphere.billingdemo.service;

import com.healsphere.billingdemo.entity.*;
import com.healsphere.billingdemo.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClaimProcessingService {

    private final ClaimRepository claimRepository;
    private final ChargeRepository chargeRepository;
    private final ClaimEventRepository claimEventRepository;
    private final EligibilityRepository eligibilityRepository;

    public ClaimProcessingService(ClaimRepository claimRepository,
                                  ChargeRepository chargeRepository,
                                  ClaimEventRepository claimEventRepository, EligibilityRepository eligibilityRepository) {
        this.claimRepository = claimRepository;
        this.chargeRepository = chargeRepository;
        this.claimEventRepository = claimEventRepository;
        this.eligibilityRepository= eligibilityRepository;
    }

    public Claim processClaim(Long claimId) {
    	
    	 System.out.println("In process claim method :" + claimId);


        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
       
        List<Charge> charges = chargeRepository.findByEncounterId(claim.getEncounterId());
        for (Charge c : charges) 
        System.out.println("Charges for encounter id: "+ c.getAmount());

        // 🔴 STEP 1: VALIDATION (REJECTION)
        String rejectionReason = validateClaim(claim, charges);
        if (rejectionReason != null) {
            claim.setStatus("REJECTED");
            claimRepository.save(claim);

            addEvent(claimId, "REJECTED", rejectionReason);
            return claim;
        }

        // 🟡 STEP 2: DENIAL CHECK
        String denialReason = checkDenial(claim, charges);
        System.out.println("Denial reason :"+ denialReason);
        if (denialReason != null) {
            claim.setStatus("DENIED");
            claimRepository.save(claim);

            addEvent(claimId, "ACCEPTED", "Claim passed validation");
            addEvent(claimId, "DENIED", denialReason);
            return claim;
        }

        // 🟢 STEP 3: APPROVED
        claim.setStatus("PAID");
        claimRepository.save(claim);

        addEvent(claimId, "ACCEPTED", "Claim passed validation");
        addEvent(claimId, "ADJUDICATED", "Claim processed by payer");
        addEvent(claimId, "PAID", "Payment processed (835)");

        return claim;
    }

    // 🔴 VALIDATION RULES
    private String validateClaim(Claim claim, List<Charge> charges) {

        if (claim.getPatientMrNo() == null || claim.getPatientMrNo().isBlank()) {
            return "Missing patient MRN";
        }

        if (charges == null || charges.isEmpty()) {
            return "No charges in claim";
        }

        for (Charge c : charges) {
            if (c.getCptCode() == null || c.getCptCode().isBlank()) {
                return "Missing CPT code";
            }
        }

        return null;
    }

    // 🟡 DENIAL RULES
    private String checkDenial(Claim claim, List<Charge> charges) {

        Eligibility eligibility = eligibilityRepository
                .findTopByPatientMrNoOrderByCheckedAtDesc(claim.getPatientMrNo())
                .orElse(null);

        if (eligibility == null) {
            return "Eligibility not checked";
        }

        if ("INACTIVE".equalsIgnoreCase(eligibility.getCoverageStatus())) {
            return "Coverage inactive";
        }

        for (Charge c : charges) {
            if ("99999".equals(c.getCptCode())) {
                return "Service not covered";
            }
        }

        if (claim.getTotalCharge() > 1000) {
            return "Deductible not met";
        }

        return null;
    }

    private void addEvent(Long claimId, String type, String message) {
        ClaimEvent event = new ClaimEvent();
        event.setClaimId(claimId);
        event.setEventType(type);
        event.setEventMessage(message);
        event.setCreatedAt(LocalDateTime.now());

        claimEventRepository.save(event);
    }
}