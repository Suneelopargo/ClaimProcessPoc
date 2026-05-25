package com.healsphere.billingdemo.repository;

import com.healsphere.billingdemo.entity.Charge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ChargeRepository extends JpaRepository<Charge, Long> {

    List<Charge> findByEncounterId(Long encounterId);

    @Transactional
    void deleteByEncounterId(Long encounterId);
}