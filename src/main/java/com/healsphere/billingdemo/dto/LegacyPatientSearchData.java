package com.healsphere.billingdemo.dto;

import java.util.List;

public class LegacyPatientSearchData {

    private List<LegacyPatientRecord> records;

    public List<LegacyPatientRecord> getRecords() {
        return records;
    }

    public void setRecords(List<LegacyPatientRecord> records) {
        this.records = records;
    }
}