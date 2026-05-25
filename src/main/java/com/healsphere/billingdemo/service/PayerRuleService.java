package com.healsphere.billingdemo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class PayerRuleService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<JsonNode> getAllPayerRules() {
        try {
            PathMatchingResourcePatternResolver resolver =
                    new PathMatchingResourcePatternResolver();

            Resource[] resources = resolver.getResources("classpath:payer-rules/*.json");

            List<JsonNode> rules = new ArrayList<>();

            for (Resource resource : resources) {
                try (InputStream inputStream = resource.getInputStream()) {
                    rules.add(objectMapper.readTree(inputStream));
                }
            }

            return rules;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load payer rules: " + e.getMessage(), e);
        }
    }

    public JsonNode getPayerRuleByCode(String payerCode) {
        return getAllPayerRules()
                .stream()
                .filter(rule ->
                        rule.has("payerCode")
                                && rule.get("payerCode").asText().equalsIgnoreCase(payerCode)
                )
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Payer rule not found: " + payerCode));
    }
}