package com.healsphere.billingdemo.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CptPricingService {

    private static final Map<String, Double> CPT_PRICING = Map.of(
            "99213", 150.0,
            "99214", 200.0,
            "93000", 250.0,
            "80050", 300.0
    );

    public Double getPrice(String cptCode) {
        return CPT_PRICING.getOrDefault(cptCode, 100.0);
    }
}