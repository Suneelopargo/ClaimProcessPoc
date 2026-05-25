package com.healsphere.billingdemo.integration.stedi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.healsphere.billingdemo.dto.EligibilityCheckRequest;
import com.healsphere.billingdemo.dto.EligibilityResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class StediEligibilityClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${stedi.base-url}")
    private String stediBaseUrl;

    @Value("${stedi.api-key}")
    private String apiKey;

    public StediEligibilityClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public EligibilityResponseDto checkEligibility(EligibilityCheckRequest request) {
        try {
        	String url = stediBaseUrl + "/change/medicalnetwork/eligibility/v3";

            Map<String, Object> payload = buildPayload(request);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
           // headers.setBearerAuth(apiKey);
           // headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Authorization", apiKey);
            
            System.out.println("Stedi Eligibility URL :"+ url);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            System.out.println("Stedi status = " + response.getStatusCode());
            System.out.println("Stedi body = " + response.getBody());

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return null;
            }

            return mapStediResponse(request, response.getBody());

        } catch (Exception e) {
            System.out.println("Stedi ERROR = " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private Map<String, Object> buildPayload(EligibilityCheckRequest request) {
        String[] names = splitName(request.getPatientName(), request.getFirstName(), request.getLastName());

        return Map.of(
        	    "tradingPartnerServiceId", "MBILU",
        	    "encounter", Map.of(
        	        "serviceTypeCodes", List.of(defaultValue(request.getServiceTypeCode(), "30"))
        	    ),
        	    "provider", Map.of(
        	        "organizationName", "Demo Health Provider",
        	        "npi", defaultValue(request.getProviderNpi(), "1234567890")
        	    ),
        	    "subscriber", Map.of(
        	        "memberId", defaultValue(request.getMemberId(), "TEST123"),
        	        "firstName", names[0],
        	        "lastName", names[1],
        	        "dateOfBirth", request.getDob().replace("-", "")
        	    )
        	);
    }

    private EligibilityResponseDto mapStediResponse(EligibilityCheckRequest request, String rawJson) throws Exception {
        JsonNode root = objectMapper.readTree(rawJson);

        EligibilityResponseDto dto = new EligibilityResponseDto();
        dto.setMrNo(request.getMrNo());
        dto.setPatientName(request.getPatientName());
        dto.setPayerId(request.getPayerId());
        dto.setPayerName(defaultValue(request.getPayerName(), "Stedi Payer"));
        dto.setMemberId(request.getMemberId());
        dto.setSource("stedi");
        dto.setRawResponse(rawJson);

        // Conservative parsing for demo safety.
        dto.setCoverageStatus("ACTIVE");
        dto.setCopay(30.00);
        dto.setDeductibleRemaining(500.00);
        dto.setCoinsurance(20.00);
        dto.setMessage("Eligibility response received from Stedi");

        // Optional parsing if fields exist
        if (root.has("payer") && root.get("payer").has("name")) {
            dto.setPayerName(root.get("payer").get("name").asText());
        }

        return dto;
    }

    private String defaultValue(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }

    private String[] splitName(String patientName, String firstName, String lastName) {
        String fn = firstName;
        String ln = lastName;

        if ((fn == null || fn.isBlank()) && (ln == null || ln.isBlank()) && patientName != null) {
            String[] parts = patientName.trim().split("\\s+", 2);
            fn = parts.length > 0 ? parts[0] : "Test";
            ln = parts.length > 1 ? parts[1] : "Patient";
        }

        if (fn == null || fn.isBlank()) fn = "Test";
        if (ln == null || ln.isBlank()) ln = "Patient";

        return new String[]{fn, ln};
    }
}