package com.healsphere.billingdemo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healsphere.billingdemo.dto.PatientDto;
import com.healsphere.billingdemo.dto.PatientSearchRequest;
import com.healsphere.billingdemo.service.PatientService;

@RestController
@RequestMapping("/api/demo/patients")
@CrossOrigin
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping("/search")
    public List<PatientDto> searchPatients(@RequestBody PatientSearchRequest request) {
        return patientService.searchPatients(request);
    }
}
