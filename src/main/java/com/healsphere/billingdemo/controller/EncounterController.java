package com.healsphere.billingdemo.controller;

import com.healsphere.billingdemo.dto.EncounterRequest;
import com.healsphere.billingdemo.service.EncounterService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo/encounters")
@CrossOrigin
public class EncounterController {

    private final EncounterService encounterService;

    public EncounterController(EncounterService encounterService) {
        this.encounterService = encounterService;
    }

    @PostMapping
    public Long createEncounter(@RequestBody EncounterRequest request) {
        return encounterService.createEncounter(request);
    }
}