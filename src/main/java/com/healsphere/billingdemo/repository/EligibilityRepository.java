package com.healsphere.billingdemo.repository;

import com.healsphere.billingdemo.entity.Eligibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EligibilityRepository extends JpaRepository<Eligibility, Long> {

    Optional<Eligibility> findTopByPatientMrNoOrderByCheckedAtDesc(String patientMrNo);
}