package com.healsphere.billingdemo.controller;

import com.healsphere.billingdemo.dto.IndiaClaimPacketDto;
import com.healsphere.billingdemo.dto.IndiaClaimValidationDto;
import com.healsphere.billingdemo.service.IndiaClaimService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo/india-claims")
@CrossOrigin
public class IndiaClaimController {

    private final IndiaClaimService indiaClaimService;

    public IndiaClaimController(IndiaClaimService indiaClaimService) {
        this.indiaClaimService = indiaClaimService;
    }

    @GetMapping("/demo-packet")
    public IndiaClaimPacketDto getDemoPacket() {
        return indiaClaimService.getDemoClaimPacket();
    }

    @PostMapping("/demo-packet/validate")
    public IndiaClaimValidationDto validateDemoPacket() {
        return indiaClaimService.validateDemoClaim();
    }
}