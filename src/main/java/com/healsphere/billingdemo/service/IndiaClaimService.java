package com.healsphere.billingdemo.service;

import com.healsphere.billingdemo.dto.IndiaClaimPacketDto;
import com.healsphere.billingdemo.dto.IndiaClaimValidationDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class IndiaClaimService {

    public IndiaClaimPacketDto getDemoClaimPacket() {
        IndiaClaimPacketDto dto = new IndiaClaimPacketDto();

        dto.setClaimId("IND-CLM-2026-00047");
        dto.setPatientName("Ramesh Kumar");
        dto.setMrn("IPD-2026-00047");
        dto.setInsurer("Demo Health Insurance India");
        dto.setPolicyNumber("DHI/IND/2026/778899");
        dto.setHospitalName("HealSphere Multispeciality Hospital");
        dto.setAdmissionDate("2026-05-03");
        dto.setDischargeDate("2026-05-08");
        dto.setDiagnosis("Acute Appendicitis");
        dto.setProcedureName("Laparoscopic Appendectomy");
        dto.setClaimAmount(84750.00);

        dto.setDocuments(List.of(
                "Admission Note.pdf",
                "Discharge Summary.pdf",
                "Final Hospital Bill.pdf",
                "Detailed Bill Breakup.pdf",
                "Pharmacy Bill.pdf",
                "Lab Bill.pdf",
                "Radiology Report and Bill.pdf",
                "Doctor Prescription.pdf",
                "Operation Theatre Notes.pdf",
                "Insurance Claim Form.pdf"
        ));

        return dto;
    }

    public IndiaClaimValidationDto validateDemoClaim() {
        IndiaClaimPacketDto packet = getDemoClaimPacket();

        List<String> passed = new ArrayList<>();
        List<String> failed = new ArrayList<>();
        List<String> actions = new ArrayList<>();

        check(packet.getDocuments().contains("Discharge Summary.pdf"),
                "Discharge summary available",
                "Missing discharge summary",
                "Upload discharge summary",
                passed, failed, actions);

        check(packet.getDocuments().contains("Final Hospital Bill.pdf"),
                "Final hospital bill available",
                "Missing final hospital bill",
                "Upload final hospital bill",
                passed, failed, actions);

        check(packet.getDocuments().contains("Detailed Bill Breakup.pdf"),
                "Detailed bill breakup available",
                "Missing detailed bill breakup",
                "Upload detailed bill breakup",
                passed, failed, actions);

        check(packet.getDocuments().contains("Pharmacy Bill.pdf"),
                "Pharmacy bill available",
                "Missing pharmacy bill",
                "Upload pharmacy bill",
                passed, failed, actions);

        check(packet.getDocuments().contains("Lab Bill.pdf"),
                "Lab bill available",
                "Missing lab bill",
                "Upload lab bill",
                passed, failed, actions);

        check(packet.getDocuments().contains("Operation Theatre Notes.pdf"),
                "OT notes available for surgical claim",
                "Missing OT notes for surgical claim",
                "Upload OT notes",
                passed, failed, actions);

        check(packet.getPolicyNumber() != null && !packet.getPolicyNumber().isBlank(),
                "Policy number captured",
                "Policy number missing",
                "Capture policy number",
                passed, failed, actions);

        check(packet.getClaimAmount() != null && packet.getClaimAmount() > 0,
                "Claim amount available",
                "Claim amount missing",
                "Verify final bill amount",
                passed, failed, actions);

        int total = passed.size() + failed.size();
        int score = total == 0 ? 0 : (int) Math.round((passed.size() * 100.0) / total);

        IndiaClaimValidationDto result = new IndiaClaimValidationDto();
        result.setClaimId(packet.getClaimId());
        result.setReadinessScore(score);
        result.setStatus(score >= 90 ? "READY_TO_SUBMIT" : "VALIDATION_FAILED");
        result.setPassedRules(passed);
        result.setFailedRules(failed);
        result.setRecommendedActions(actions);

        return result;
    }

    private void check(
            boolean condition,
            String passMessage,
            String failMessage,
            String action,
            List<String> passed,
            List<String> failed,
            List<String> actions
    ) {
        if (condition) {
            passed.add(passMessage);
        } else {
            failed.add(failMessage);
            actions.add(action);
        }
    }
}