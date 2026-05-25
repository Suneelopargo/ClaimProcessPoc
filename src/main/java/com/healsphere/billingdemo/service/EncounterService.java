package com.healsphere.billingdemo.service;

import com.healsphere.billingdemo.dto.*;
import com.healsphere.billingdemo.entity.*;
import com.healsphere.billingdemo.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class EncounterService {

    private final EncounterRepository encounterRepository;
    private final ChargeRepository chargeRepository;
    private final CptPricingService cptPricingService;

    public EncounterService(EncounterRepository encounterRepository, CptPricingService cptPricingService,
                            ChargeRepository chargeRepository) {
        this.encounterRepository = encounterRepository;
        this.chargeRepository = chargeRepository;
        this.cptPricingService=cptPricingService;
    }

    public Long createEncounter(EncounterRequest request) {

        Encounter encounter = new Encounter();
        encounter.setPatientMrNo(request.getPatientMrNo());
        encounter.setPatientName(request.getPatientName());
        encounter.setVisitType(request.getVisitType());
        encounter.setProviderName(request.getProviderName());
        encounter.setServiceDate(LocalDate.parse(request.getServiceDate()));
        encounter.setStatus("CREATED");
        encounter.setCreatedAt(LocalDateTime.now());

        encounter = encounterRepository.save(encounter);

        for (ChargeRequest c : request.getCharges()) {
            Charge charge = new Charge();
            charge.setEncounterId(encounter.getId());
            charge.setCptCode(c.getCptCode());
            charge.setIcd10Code(c.getIcd10Code());
            charge.setDescription(c.getDescription());
            charge.setUnits(c.getUnits());
            charge.setAmount(
            	    c.getAmount() != null 
            	        ? c.getAmount() 
            	        : cptPricingService.getPrice(c.getCptCode())
            	);

            chargeRepository.save(charge);
        }

        return encounter.getId();
    }
}