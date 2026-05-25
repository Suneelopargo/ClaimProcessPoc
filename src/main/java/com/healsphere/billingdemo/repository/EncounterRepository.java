package com.healsphere.billingdemo.repository;

import com.healsphere.billingdemo.entity.Encounter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EncounterRepository extends JpaRepository<Encounter, Long> {

    List<Encounter> findByPatientMrNoContainingIgnoreCaseOrderByCreatedAtDesc(String patientMrNo);

    List<Encounter> findByPatientNameContainingIgnoreCaseOrderByCreatedAtDesc(String patientName);
}