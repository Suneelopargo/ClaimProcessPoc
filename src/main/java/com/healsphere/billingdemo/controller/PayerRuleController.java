package com.healsphere.billingdemo.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.healsphere.billingdemo.service.PayerRuleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/india-claims/payer-rules")
@CrossOrigin
public class PayerRuleController {

    private final PayerRuleService payerRuleService;

    public PayerRuleController(PayerRuleService payerRuleService) {
        this.payerRuleService = payerRuleService;
    }

    @GetMapping
    public List<JsonNode> getAllPayerRules() {
        return payerRuleService.getAllPayerRules();
    }

    @GetMapping("/{payerCode}")
    public JsonNode getPayerRuleByCode(@PathVariable String payerCode) {
        return payerRuleService.getPayerRuleByCode(payerCode);
    }
}