package com.healsphere.billingdemo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class IndiaClaimPortalSubmissionService {

    private final WebClient webClient;

    public IndiaClaimPortalSubmissionService(
            @Value("${india.claims.ai-service-url}") String aiServiceUrl
    ) {
        this.webClient = WebClient.builder()
                .baseUrl(aiServiceUrl)
                .build();
    }

    public String submitToTokenPortal() {
        return webClient.post()
                .uri("/submit-to-token-portal")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}