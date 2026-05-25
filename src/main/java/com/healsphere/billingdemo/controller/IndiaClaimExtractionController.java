package com.healsphere.billingdemo.controller;

import com.healsphere.billingdemo.service.IndiaClaimExtractionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/demo/india-claims/extract")
@CrossOrigin
public class IndiaClaimExtractionController {

    private final IndiaClaimExtractionService extractionService;

    public IndiaClaimExtractionController(IndiaClaimExtractionService extractionService) {
        this.extractionService = extractionService;
    }

    @PostMapping("/final-bill")
    public String extractFinalBill(@RequestParam("file") MultipartFile file) {
        return extractionService.extractFinalBill(file);
    }
    
    @PostMapping("/mediassist-jpeg")
    public String extractMediAssistJpeg(@RequestParam("file") MultipartFile file) {
        return extractionService.extractMediAssistJpeg(file);
    }
}