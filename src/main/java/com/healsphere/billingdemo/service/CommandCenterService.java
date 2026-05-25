package com.healsphere.billingdemo.service;

import com.healsphere.billingdemo.dto.CommandCenterWorkqueueDto;
import com.healsphere.billingdemo.entity.Charge;
import com.healsphere.billingdemo.entity.Claim;
import com.healsphere.billingdemo.entity.Eligibility;
import com.healsphere.billingdemo.entity.Encounter;
import com.healsphere.billingdemo.entity.Payment;
import com.healsphere.billingdemo.repository.ChargeRepository;
import com.healsphere.billingdemo.repository.ClaimRepository;
import com.healsphere.billingdemo.repository.EligibilityRepository;
import com.healsphere.billingdemo.repository.EncounterRepository;
import com.healsphere.billingdemo.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CommandCenterService {

    private final ClaimRepository claimRepository;
    private final EncounterRepository encounterRepository;
    private final EligibilityRepository eligibilityRepository;
    private final PaymentRepository paymentRepository;
    private final ChargeRepository chargeRepository;

    public CommandCenterService(
            ClaimRepository claimRepository,
            EncounterRepository encounterRepository,
            EligibilityRepository eligibilityRepository,
            PaymentRepository paymentRepository,
            ChargeRepository chargeRepository
    ) {
        this.claimRepository = claimRepository;
        this.encounterRepository = encounterRepository;
        this.eligibilityRepository = eligibilityRepository;
        this.paymentRepository = paymentRepository;
        this.chargeRepository = chargeRepository;
    }

    public List<CommandCenterWorkqueueDto> getWorkqueue() {
        return claimRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapClaim)
                .toList();
    }

    private CommandCenterWorkqueueDto mapClaim(Claim claim) {
        Optional<Encounter> encounterOpt = encounterRepository.findById(claim.getEncounterId());
        Optional<Eligibility> eligibilityOpt =
                eligibilityRepository.findTopByPatientMrNoOrderByCheckedAtDesc(claim.getPatientMrNo());

        List<Payment> payments = paymentRepository.findByClaimId(claim.getId());
        List<Charge> charges = chargeRepository.findByEncounterId(claim.getEncounterId());

        double insurancePaid = payments.stream()
                .filter(p -> "INSURANCE".equalsIgnoreCase(p.getPaymentType()))
                .mapToDouble(p -> p.getAmount() == null ? 0.0 : p.getAmount())
                .sum();

        double patientPaid = payments.stream()
                .filter(p -> "PATIENT".equalsIgnoreCase(p.getPaymentType()))
                .mapToDouble(p -> p.getAmount() == null ? 0.0 : p.getAmount())
                .sum();

        double total = claim.getTotalCharge() == null ? 0.0 : claim.getTotalCharge();
        double adjustment = "PAID".equalsIgnoreCase(claim.getStatus()) ? 20.0 : 0.0;
        double patientDue = Math.max(total - insurancePaid - patientPaid - adjustment, 0.0);

        String coverageStatus = eligibilityOpt.map(Eligibility::getCoverageStatus).orElse("");
        boolean hasMissingCpt = charges.stream()
                .anyMatch(c -> c.getCptCode() == null || c.getCptCode().isBlank());
        boolean hasNonCoveredCpt = charges.stream()
                .anyMatch(c -> "99999".equals(c.getCptCode()));

        DerivedAction action = deriveAction(
                claim.getStatus(),
                coverageStatus,
                hasMissingCpt,
                hasNonCoveredCpt,
                patientDue
        );

        CommandCenterWorkqueueDto dto = new CommandCenterWorkqueueDto();
        dto.setClaimId(claim.getId());
        dto.setClaimNumber(claim.getClaimNumber());
        dto.setPatientMrNo(claim.getPatientMrNo());
        dto.setPatientName(encounterOpt.map(Encounter::getPatientName).orElse("Unknown Patient"));
        dto.setPayor(eligibilityOpt.map(Eligibility::getPayerName).orElse("Demo Payor"));
        dto.setAmount(total);
        dto.setStatus(action.status);
        dto.setExceptionReason(action.exceptionReason);
        dto.setNextBestAction(action.nextBestAction);
        dto.setOwner(action.owner);
        dto.setScenario(action.scenario);
        dto.setConfidence(action.confidence);
        dto.setAging(calculateAging(claim.getCreatedAt()));

        return dto;
    }

    private DerivedAction deriveAction(
            String claimStatus,
            String coverageStatus,
            boolean hasMissingCpt,
            boolean hasNonCoveredCpt,
            double patientDue
    ) {
        if (hasMissingCpt || "REJECTED".equalsIgnoreCase(claimStatus)) {
            return new DerivedAction(
                    "REJECTED",
                    "VALIDATION_ERROR",
                    "Fix missing CPT / ICD and reprocess",
                    "Billing Analyst",
                    "Missing CPT / Validation",
                    94
            );
        }

        if ("INACTIVE".equalsIgnoreCase(coverageStatus)) {
            return new DerivedAction(
                    "DENIED",
                    "COVERAGE_INACTIVE",
                    "Verify coverage or collect updated insurance",
                    "Eligibility Team",
                    "Inactive Coverage",
                    92
            );
        }

        if (hasNonCoveredCpt || "DENIED".equalsIgnoreCase(claimStatus)) {
            return new DerivedAction(
                    "DENIED",
                    "SERVICE_NOT_COVERED",
                    "Review denial, appeal, or bill patient",
                    "Denial Team",
                    "Service Not Covered",
                    91
            );
        }

        if ("PAID".equalsIgnoreCase(claimStatus) && patientDue > 0) {
            return new DerivedAction(
                    "PAID",
                    "PAYMENT_PENDING",
                    "Collect patient balance",
                    "Payment Desk",
                    "Patient Due",
                    96
            );
        }

        if ("PAID".equalsIgnoreCase(claimStatus) && patientDue == 0) {
            return new DerivedAction(
                    "PAID",
                    "COMPLETE",
                    "No action required",
                    "Automation Agent",
                    "Complete",
                    99
            );
        }

        if ("DRAFT".equalsIgnoreCase(claimStatus) || "SUBMITTED".equalsIgnoreCase(claimStatus)) {
            return new DerivedAction(
                    "READY",
                    "READY_FOR_PROCESSING",
                    "Process claim",
                    "Automation Agent",
                    "Ready",
                    95
            );
        }

        return new DerivedAction(
                "MANUAL_REVIEW",
                "NEEDS_REVIEW",
                "Review claim details",
                "Coding Team",
                "Manual Review",
                80
        );
    }

    private String calculateAging(LocalDateTime createdAt) {
        if (createdAt == null) return "—";

        Duration duration = Duration.between(createdAt, LocalDateTime.now());

        if (duration.toHours() < 1) {
            return duration.toMinutes() + "m";
        }

        if (duration.toHours() < 24) {
            return duration.toHours() + "h";
        }

        return duration.toDays() + "d";
    }

    private static class DerivedAction {
        String status;
        String exceptionReason;
        String nextBestAction;
        String owner;
        String scenario;
        Integer confidence;

        DerivedAction(
                String status,
                String exceptionReason,
                String nextBestAction,
                String owner,
                String scenario,
                Integer confidence
        ) {
            this.status = status;
            this.exceptionReason = exceptionReason;
            this.nextBestAction = nextBestAction;
            this.owner = owner;
            this.scenario = scenario;
            this.confidence = confidence;
        }
    }
}