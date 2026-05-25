package com.healsphere.billingdemo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import com.healsphere.billingdemo.dto.StakeholderNotificationRequest;

@Service
public class IndiaClaimExtractionService {

    private final WebClient webClient;

    public IndiaClaimExtractionService(
            @Value("${india.claims.ai-service-url}") String aiServiceUrl
    ) {
        this.webClient = WebClient.builder()
                .baseUrl(aiServiceUrl)
                .build();
    }

    public String extractFinalBill(MultipartFile file) {
        try {
            ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };

            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("file", fileResource)
                    .filename(file.getOriginalFilename())
                    .contentType(MediaType.APPLICATION_PDF);

            return webClient.post()
                    .uri("/extract-final-bill")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .bodyValue(builder.build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

        } catch (Exception e) {
            throw new RuntimeException("Final bill extraction failed: " + e.getMessage(), e);
        }
    }
    
    public String extractMediAssistJpeg(MultipartFile file) {
        try {
            ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };

            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("file", fileResource)
                    .filename(file.getOriginalFilename())
                    .contentType(MediaType.IMAGE_JPEG);

            return webClient.post()
                    .uri("/extract-mediassist-jpeg")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .bodyValue(builder.build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

        } catch (Exception e) {
            throw new RuntimeException("MediAssist JPEG extraction failed: " + e.getMessage(), e);
        }
    }
    
    public String submitMediAssistPortal() {
        return webClient.post()
                .uri("/portal/submit/mediassist")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
    
    public String sendCorrectionEmail(
            StakeholderNotificationRequest request
    ) {
        return webClient.post()
                .uri("/notifications/send-correction-email")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
    
    public String sendCorrectionWhatsApp(
            StakeholderNotificationRequest request
    ) {
        return webClient.post()
                .uri("/notifications/send-correction-whatsapp")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}