package com.healsphere.billingdemo.controller;

import com.healsphere.billingdemo.dto.BalanceResponseDto;
import com.healsphere.billingdemo.dto.ClaimCreateRequest;
import com.healsphere.billingdemo.dto.ClaimEventDto;
import com.healsphere.billingdemo.dto.ClaimResponseDto;
import com.healsphere.billingdemo.dto.ClaimUpdateRequest;
import com.healsphere.billingdemo.dto.PaymentRequest;
/*import com.healsphere.billingdemo.entity.Claim;
import com.healsphere.billingdemo.service.ClaimProcessingService;*/
import com.healsphere.billingdemo.service.ClaimService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/claims")
@CrossOrigin
public class ClaimController {

    private final ClaimService claimService;
   
    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
        
    }

    @PostMapping
    public ClaimResponseDto createClaimDraft(@RequestBody ClaimCreateRequest request) {
        return claimService.createClaimDraft(request);
    }

    @PostMapping("/{id}/submit")
    public ClaimResponseDto submitClaim(@PathVariable("id") Long claimId) {
        return claimService.submitClaim(claimId);
    }

    @PostMapping("/{id}/simulate/happy-path")
    public ClaimResponseDto simulateHappyPath(@PathVariable("id") Long claimId) {
        return claimService.simulateHappyPath(claimId);
    }

    @PostMapping("/{id}/simulate/rejection")
    public ClaimResponseDto simulateRejection(@PathVariable("id") Long claimId) {
        return claimService.simulateRejection(claimId);
    }

    @PostMapping("/{id}/simulate/denial")
    public ClaimResponseDto simulateDenial(@PathVariable("id") Long claimId) {
        return claimService.simulateDenial(claimId);
    }

    @GetMapping("/{id}")
    public ClaimResponseDto getClaim(@PathVariable("id") Long claimId) {
        return claimService.getClaimById(claimId);
    }

    @GetMapping("/{id}/timeline")
    public List<ClaimEventDto> getTimeline(@PathVariable("id") Long claimId) {
        return claimService.getTimeline(claimId);
    }
    
    @PostMapping("/{id}/balance")
    public BalanceResponseDto getBalance(@PathVariable("id") Long claimId) {
        return claimService.getBalance(claimId);
    }
    
    @PostMapping("/payment")
    public void postPayment(@RequestBody PaymentRequest request) {
        claimService.postPayment(request);
    }
    
    // submit to stedi to test external insurance provider integration
    @PostMapping("/{id}/submit-to-stedi")
    public ClaimResponseDto submitToStedi(@PathVariable("id") Long claimId) {
        return claimService.submitToStedi(claimId);
    }
    @PostMapping("/{id}/process")
    public ClaimResponseDto processClaim(@PathVariable Long id) {
        return claimService.processClaim(id);
    }
    
    @PutMapping("/{id}")
    public ClaimResponseDto updateClaim(
            @PathVariable Long id,
            @RequestBody ClaimUpdateRequest request) {

        return claimService.updateClaim(id, request);
    }
}