package com.healsphere.billingdemo.service;

import com.healsphere.billingdemo.dto.BalanceResponseDto;
import com.healsphere.billingdemo.dto.ChargeRequest;
import com.healsphere.billingdemo.dto.ClaimCreateRequest;
import com.healsphere.billingdemo.dto.ClaimEventDto;
import com.healsphere.billingdemo.dto.ClaimResponseDto;
import com.healsphere.billingdemo.dto.ClaimUpdateRequest;
import com.healsphere.billingdemo.dto.PaymentRequest;
import com.healsphere.billingdemo.dto.StediClaimSubmissionResult;
import com.healsphere.billingdemo.entity.Claim;
import com.healsphere.billingdemo.entity.ClaimEvent;
import com.healsphere.billingdemo.entity.Encounter;
import com.healsphere.billingdemo.entity.Payment;
import com.healsphere.billingdemo.integration.stedi.StediClaimClient;
import com.healsphere.billingdemo.entity.Charge;
import com.healsphere.billingdemo.repository.ClaimEventRepository;
import com.healsphere.billingdemo.repository.ClaimRepository;
import com.healsphere.billingdemo.repository.EncounterRepository;
import com.healsphere.billingdemo.repository.PaymentRepository;
import com.healsphere.billingdemo.repository.ChargeRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ClaimEventRepository claimEventRepository;
    private final ChargeRepository chargeRepository;
    private final EncounterRepository encounterRepository;
    private final StediClaimClient stediClaimClient;
    private final PaymentRepository paymentRepository;
    private final ClaimProcessingService claimProcessingService;


    @Value("${stedi.claims.enabled:false}")
    private boolean stediClaimsEnabled;

    public ClaimService(ClaimRepository claimRepository,
                        ClaimEventRepository claimEventRepository,
                        ChargeRepository chargeRepository,
                        EncounterRepository encounterRepository,
                        PaymentRepository paymentRepository,
                        ClaimProcessingService claimProcessingService,
                        StediClaimClient stediClaimClient) {
        this.claimRepository = claimRepository;
        this.claimEventRepository = claimEventRepository;
        this.chargeRepository = chargeRepository;
        this.encounterRepository = encounterRepository;
        this.stediClaimClient = stediClaimClient;
		this.paymentRepository = paymentRepository;
		this.claimProcessingService=claimProcessingService;
    }

    public ClaimResponseDto createClaimDraft(ClaimCreateRequest request) {
        List<Charge> charges = chargeRepository.findByEncounterId(request.getEncounterId());

        double totalCharge = charges.stream()
                .mapToDouble(c -> c.getAmount() != null ? c.getAmount() : 0.0)
                .sum();

        Claim claim = new Claim();
        claim.setEncounterId(request.getEncounterId());
        claim.setPatientMrNo(request.getPatientMrNo());
        claim.setClaimNumber(generateClaimNumber());
        claim.setTotalCharge(totalCharge);
        claim.setStatus("DRAFT");
        claim.setCreatedAt(LocalDateTime.now());

        claim = claimRepository.save(claim);

        addEvent(claim.getId(), "DRAFT_CREATED", "Claim draft created", "{\"status\":\"DRAFT\"}");

        return mapToDto(claim);
    }

    public ClaimResponseDto submitClaim(Long claimId) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));

        claim.setStatus("SUBMITTED");
        claim.setSubmittedAt(LocalDateTime.now());
        claim.setStediTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8));
        claim.setStediCorrelationId("CORR-" + UUID.randomUUID().toString().substring(0, 8));

        claim = claimRepository.save(claim);

        addEvent(
                claim.getId(),
                "SUBMITTED",
                "837 claim submitted to clearinghouse",
                "{\"transactionId\":\"" + claim.getStediTransactionId() + "\",\"correlationId\":\"" + claim.getStediCorrelationId() + "\"}"
        );

        return mapToDto(claim);
    }

    public ClaimResponseDto simulateHappyPath(Long claimId) {
        Claim claim = getClaim(claimId);
        claim.setStatus("PAID");
        claimRepository.save(claim);

        addEvent(claimId, "ACCEPTED", "277CA accepted claim", "{\"status\":\"ACCEPTED\"}");
        addEvent(claimId, "ADJUDICATED", "Claim adjudicated by payer", "{\"status\":\"ADJUDICATED\"}");
        addEvent(claimId, "PAID", "835 payment posted", "{\"insurancePaid\":100,\"adjustment\":20,\"patientDue\":30}");

        return mapToDto(claim);
    }

    public ClaimResponseDto simulateRejection(Long claimId) {
        Claim claim = getClaim(claimId);
        claim.setStatus("REJECTED");
        claimRepository.save(claim);

        addEvent(claimId, "REJECTED", "277CA rejected claim due to subscriber mismatch", "{\"status\":\"REJECTED\"}");

        return mapToDto(claim);
    }

    public ClaimResponseDto simulateDenial(Long claimId) {
        Claim claim = getClaim(claimId);
        claim.setStatus("DENIED");
        claimRepository.save(claim);

        addEvent(claimId, "ACCEPTED", "277CA accepted claim", "{\"status\":\"ACCEPTED\"}");
        addEvent(claimId, "DENIED", "835 denied service not covered", "{\"status\":\"DENIED\",\"reason\":\"Service not covered\"}");

        return mapToDto(claim);
    }

    public ClaimResponseDto getClaimById(Long claimId) {
        Claim claim = getClaim(claimId);
        return mapToDto(claim);
    }

    public List<ClaimEventDto> getTimeline(Long claimId) {
        return claimEventRepository.findByClaimIdOrderByCreatedAtAsc(claimId)
                .stream()
                .map(this::mapEventDto)
                .toList();
    }

    private Claim getClaim(Long claimId) {
        return claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
    }

    private void addEvent(Long claimId, String eventType, String message, String eventData) {
        ClaimEvent event = new ClaimEvent();
        event.setClaimId(claimId);
        event.setEventType(eventType);
        event.setEventMessage(message);
        event.setEventData(eventData);
        event.setCreatedAt(LocalDateTime.now());
        claimEventRepository.save(event);
    }

    private String generateClaimNumber() {
        return "CLM-" + System.currentTimeMillis();
    }

    private ClaimResponseDto mapToDto(Claim claim) {
        ClaimResponseDto dto = new ClaimResponseDto();
        dto.setId(claim.getId());
        dto.setClaimNumber(claim.getClaimNumber());
        dto.setEncounterId(claim.getEncounterId());
        dto.setPatientMrNo(claim.getPatientMrNo());
        dto.setTotalCharge(claim.getTotalCharge());
        dto.setStatus(claim.getStatus());
        dto.setStediTransactionId(claim.getStediTransactionId());
        dto.setStediCorrelationId(claim.getStediCorrelationId());
        return dto;
    }

    private ClaimEventDto mapEventDto(ClaimEvent event) {
        ClaimEventDto dto = new ClaimEventDto();
        dto.setEventType(event.getEventType());
        dto.setEventMessage(event.getEventMessage());
        dto.setEventData(event.getEventData());
        dto.setCreatedAt(event.getCreatedAt() != null ? event.getCreatedAt().toString() : null);
        return dto;
    }
    
    // submitting to stedi for extrnal insurance provider integration
    
    public ClaimResponseDto submitToStedi(Long claimId) {

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));

        Encounter encounter = encounterRepository.findById(claim.getEncounterId())
                .orElseThrow(() -> new RuntimeException("Encounter not found"));

        List<Charge> charges = chargeRepository.findByEncounterId(claim.getEncounterId());

        StediClaimSubmissionResult result =
                stediClaimClient.submitProfessionalClaim(claim, encounter, charges);

        if (!result.isSuccess()) {
            addEvent(
                    claimId,
                    "STEDI_SUBMISSION_FAILED",
                    result.getMessage(),
                    result.getRawResponse()
            );

            throw new RuntimeException("Stedi submission failed: " + result.getMessage());
        }

        // Update claim with Stedi details
        claim.setStediTransactionId(result.getTransactionId());
        claim.setStediCorrelationId(result.getCorrelationId());

        claimRepository.save(claim);

        // Add timeline event
        addEvent(
                claimId,
                "STEDI_SUBMITTED",
                "Claim submitted to Stedi clearinghouse",
                result.getRawResponse()
        );

        return mapToDto(claim);
    }
    public BalanceResponseDto getBalance(Long claimId) {

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));

        List<Payment> payments = paymentRepository.findByClaimId(claimId);

        double insurancePaid = payments.stream()
                .filter(p -> "INSURANCE".equals(p.getPaymentType()))
                .mapToDouble(Payment::getAmount)
                .sum();

        double patientPaid = payments.stream()
                .filter(p -> "PATIENT".equals(p.getPaymentType()))
                .mapToDouble(Payment::getAmount)
                .sum();

        double adjustments = 20.0; // simulated (from 835)

        double totalCharge = claim.getTotalCharge() != null ? claim.getTotalCharge() : 0.0;

        double patientDue = totalCharge - insurancePaid - adjustments - patientPaid;

        BalanceResponseDto dto = new BalanceResponseDto();
        dto.setClaimId(claimId);
        dto.setTotalCharge(totalCharge);
        dto.setInsurancePaid(insurancePaid);
        dto.setAdjustments(adjustments);
        dto.setPatientPaid(patientPaid);
        dto.setPatientDue(patientDue);

        return dto;
    }
    public void postPayment(PaymentRequest request) {

        Claim claim = claimRepository.findById(request.getClaimId())
                .orElseThrow(() -> new RuntimeException("Claim not found"));

        Payment payment = new Payment();
        payment.setClaimId(request.getClaimId());
        payment.setPatientMrNo(claim.getPatientMrNo()); // 🔥 FIX
        payment.setPaymentType(request.getPaymentType());
        payment.setAmount(request.getAmount());
        payment.setReferenceNumber("PMT-" + System.currentTimeMillis());
        payment.setCreatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        addEvent(
                request.getClaimId(),
                "PAYMENT_POSTED",
                request.getPaymentType() + " payment received",
                "{\"amount\":" + request.getAmount() + "}"
        );
    }
    
    public ClaimResponseDto processClaim(Long claimId) {
        Claim claim = claimProcessingService.processClaim(claimId);
        return mapToDto(claim);
    }
    
    public ClaimResponseDto updateClaim(Long claimId, ClaimUpdateRequest request) {

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));

        // Update basic fields
        claim.setPatientMrNo(request.getPatientMrNo());

        claimRepository.save(claim);

        // 🔥 IMPORTANT: delete old charges
        chargeRepository.deleteByEncounterId(claim.getEncounterId());

        // 🔥 Recreate charges
        for (ChargeRequest c : request.getCharges()) {

            Charge charge = new Charge();
            charge.setEncounterId(claim.getEncounterId());
            charge.setCptCode(c.getCptCode());
            charge.setIcd10Code(c.getIcd10Code());
            charge.setUnits(c.getUnits());
            charge.setAmount(c.getAmount());

            chargeRepository.save(charge);
        }

        addEvent(claimId, "UPDATED", "Claim modified by user", null);

        return mapToDto(claim);
    }
}