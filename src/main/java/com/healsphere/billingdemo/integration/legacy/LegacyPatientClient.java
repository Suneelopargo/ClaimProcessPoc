package com.healsphere.billingdemo.integration.legacy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healsphere.billingdemo.dto.LegacyPatientSearchApiResponse;
import com.healsphere.billingdemo.dto.PatientSearchRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class LegacyPatientClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${legacy.base-url}")
    private String baseUrl;

    public LegacyPatientClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public LegacyPatientSearchApiResponse searchPatients(PatientSearchRequest request) {
        try {
            String url = baseUrl + "/registration/patients/search";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));

            HttpEntity<PatientSearchRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            System.out.println("Legacy status = " + response.getStatusCode());
            System.out.println("Legacy raw body = " + response.getBody());

            if (response.getBody() == null || response.getBody().isBlank()) {
                return null;
            }

            return objectMapper.readValue(response.getBody(), LegacyPatientSearchApiResponse.class);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}