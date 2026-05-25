package com.healsphere.billingdemo.controller;

import com.healsphere.billingdemo.dto.StakeholderNotificationRequest;
import com.healsphere.billingdemo.service.IndiaClaimExtractionService;
import com.healsphere.billingdemo.service.IndiaClaimPortalSubmissionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo/india-claims/portal")
@CrossOrigin
public class IndiaClaimPortalSubmissionController {

    private final IndiaClaimPortalSubmissionService portalSubmissionService;
    private final IndiaClaimExtractionService extractionService;

    public IndiaClaimPortalSubmissionController(
            IndiaClaimPortalSubmissionService portalSubmissionService, IndiaClaimExtractionService extractionService
    ) {
        this.portalSubmissionService = portalSubmissionService;
        this.extractionService = extractionService;
    }

    @PostMapping("/submit")
    public String submitToTokenPortal() {
        return portalSubmissionService.submitToTokenPortal();
    }
    
    @PostMapping("/submit/MEDIASSIST_TPA")
    public String submitMediAssistPortal() {
        return extractionService.submitMediAssistPortal();
    }
    
    
    @PostMapping("/notifications/send-correction-email")
    public String sendCorrectionEmail(
            @RequestBody StakeholderNotificationRequest request
    ) {
        return extractionService.sendCorrectionEmail(request);
    }
    
    @PostMapping("/notifications/send-correction-whatsapp")
    public String sendCorrectionWhatsApp(
            @RequestBody StakeholderNotificationRequest request
    ) {
        return extractionService.sendCorrectionWhatsApp(request);
    }
    
}