package com.healsphere.billingdemo.controller;

import com.healsphere.billingdemo.dto.EligibilityCheckRequest;
import com.healsphere.billingdemo.dto.EligibilityResponseDto;
import com.healsphere.billingdemo.service.EligibilityService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo/eligibility")
@CrossOrigin
public class EligibilityController {

    private final EligibilityService eligibilityService;

    public EligibilityController(EligibilityService eligibilityService) {
        this.eligibilityService = eligibilityService;
    }

    @PostMapping("/check")
    public EligibilityResponseDto checkEligibility(@RequestBody EligibilityCheckRequest request) {
        return eligibilityService.checkEligibility(request);
    }
    @PostMapping("/check-with-stedi")
    public EligibilityResponseDto checkWithStedi(@RequestBody EligibilityCheckRequest request) {
        return eligibilityService.checkEligibilityWithStedi(request);
    }
}