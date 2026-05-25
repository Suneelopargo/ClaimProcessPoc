package com.healsphere.billingdemo.integration.stedi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.healsphere.billingdemo.dto.StediClaimSubmissionResult;
import com.healsphere.billingdemo.entity.Charge;
import com.healsphere.billingdemo.entity.Claim;
import com.healsphere.billingdemo.entity.Encounter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Component
public class StediClaimClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${stedi.api-key}")
    private String apiKey;

    @Value("${stedi.claims.base-url}")
    private String baseUrl;

    @Value("${stedi.claims.use-test-payer:true}")
    private boolean useTestPayer;

    @Value("${stedi.claims.default-billing-npi}")
    private String billingNpi;

    @Value("${stedi.claims.default-billing-tax-id}")
    private String billingTaxId;

    @Value("${stedi.claims.default-taxonomy-code}")
    private String taxonomyCode;

    @Value("${stedi.claims.default-provider-name}")
    private String providerName;

    @Value("${stedi.claims.default-contact-name}")
    private String contactName;

    @Value("${stedi.claims.default-contact-phone}")
    private String contactPhone;

    public StediClaimClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public StediClaimSubmissionResult submitProfessionalClaim(Claim claim,
                                                              Encounter encounter,
                                                              List<Charge> charges) {
        StediClaimSubmissionResult result = new StediClaimSubmissionResult();

        try {
            String url = baseUrl + "/change/medicalnetwork/professionalclaims/v3/submission";

            Map<String, Object> payload = buildPayload(claim, encounter, charges);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        //    headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Authorization", apiKey);
            headers.set("Idempotency-Key", UUID.randomUUID().toString());
            
            System.out.println("Stedi claims url: "+url);
            System.out.println("Stedi api key: "+apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            result.setRawResponse(response.getBody());

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                result.setSuccess(false);
                result.setMessage("Stedi claim submission failed");
                return result;
            }

            JsonNode root = objectMapper.readTree(response.getBody());

            result.setSuccess(true);
            result.setTransactionId(readText(root, "transactionId"));
            result.setCorrelationId(readText(root, "businessIdentifier"));
            if (result.getCorrelationId() == null) {
                result.setCorrelationId(readText(root, "correlationId"));
            }
            result.setMessage("837P submitted to Stedi");
            return result;

        } catch (Exception e) {
            e.printStackTrace();
            result.setSuccess(false);
            result.setMessage("Error calling Stedi: " + e.getMessage());
            return result;
        }
    }

    private Map<String, Object> buildPayload(Claim claim, Encounter encounter, List<Charge> charges) {
        Map<String, Object> billingAddress = new LinkedHashMap<>();
        billingAddress.put("address1", "123 Some St");
        billingAddress.put("city", "A City");
        billingAddress.put("state", "NY");
        billingAddress.put("postalCode", "123450000");

        Map<String, Object> billingContact = new LinkedHashMap<>();
        billingContact.put("name", contactName);
        billingContact.put("phoneNumber", contactPhone);

        Map<String, Object> billing = new LinkedHashMap<>();
        billing.put("providerType", "BillingProvider");
        billing.put("organizationName", providerName);
        billing.put("npi", billingNpi);
        billing.put("employerId", billingTaxId);
        billing.put("taxonomyCode", taxonomyCode);
        billing.put("address", billingAddress);
        billing.put("contactInformation", billingContact);

        Map<String, Object> subscriber = new LinkedHashMap<>();
        subscriber.put("memberId", "MEM-" + claim.getPatientMrNo());
        subscriber.put("firstName", deriveFirstName(encounter.getPatientName()));
        subscriber.put("lastName", deriveLastName(encounter.getPatientName()));

        Map<String, Object> patient = new LinkedHashMap<>();
        patient.put("firstName", deriveFirstName(encounter.getPatientName()));
        patient.put("lastName", deriveLastName(encounter.getPatientName()));

        List<Map<String, Object>> serviceLines = new ArrayList<>();
        int line = 1;
        for (Charge c : charges) {
            Map<String, Object> procedure = new LinkedHashMap<>();
            procedure.put("procedureCode", c.getCptCode());

            Map<String, Object> professionalService = new LinkedHashMap<>();
            professionalService.put("lineItemChargeAmount", formatAmount(c.getAmount()));
            professionalService.put("placeOfServiceCode", "11");
            professionalService.put("procedure", procedure);
            professionalService.put("serviceUnitCount", String.valueOf(c.getUnits() == null ? 1 : c.getUnits()));
            professionalService.put("lineNumber", String.valueOf(line++));

            if (c.getIcd10Code() != null) {
                professionalService.put("diagnosisPointer", List.of("1"));
            }

            serviceLines.add(professionalService);
        }

        List<Map<String, Object>> diagnosisCodes = new ArrayList<>();
        String diagnosis = charges.isEmpty() ? "J10.1" : defaultValue(charges.get(0).getIcd10Code(), "J10.1");
        Map<String, Object> dx = new LinkedHashMap<>();
        dx.put("diagnosisCode", diagnosis);
        dx.put("diagnosisTypeCode", "ABK");
        diagnosisCodes.add(dx);

        Map<String, Object> claimInformation = new LinkedHashMap<>();
        claimInformation.put("patientControlNumber", claim.getClaimNumber());
        claimInformation.put("claimChargeAmount", formatAmount(claim.getTotalCharge()));
        claimInformation.put("claimFrequencyCode", "1");
        claimInformation.put("claimFilingCode", "CI");
        claimInformation.put("placeOfServiceCode", "11");
        claimInformation.put("benefitsAssignmentCertificationIndicator", "Y");
        claimInformation.put("planParticipationCode", "A");
        claimInformation.put("healthCareCodeInformation", diagnosisCodes);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("tradingPartnerName", useTestPayer ? "Stedi Test Payer" : "Demo Payer");
        payload.put("tradingPartnerServiceId", useTestPayer ? "STEDITEST" : "MOCKPAYER");
        payload.put("usageIndicator", "T");
        payload.put("billing", billing);
        payload.put("subscriber", subscriber);
        payload.put("patient", patient);
        payload.put("claimInformation", claimInformation);
        payload.put("serviceLines", serviceLines);

        return payload;
    }

    private String deriveFirstName(String fullName) {
        if (fullName == null || fullName.isBlank()) return "Test";
        String[] parts = fullName.trim().split("\\s+");
        return parts[0];
    }

    private String deriveLastName(String fullName) {
        if (fullName == null || fullName.isBlank()) return "Patient";
        String[] parts = fullName.trim().split("\\s+", 2);
        return parts.length > 1 ? parts[1] : "Patient";
    }

    private String defaultValue(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }

    private String formatAmount(Double amount) {
        double value = amount == null ? 0.0 : amount;
        return String.format(java.util.Locale.US, "%.2f", value);
    }

    private String readText(JsonNode root, String fieldName) {
        JsonNode node = root.get(fieldName);
        return node != null && !node.isNull() ? node.asText() : null;
    }
}