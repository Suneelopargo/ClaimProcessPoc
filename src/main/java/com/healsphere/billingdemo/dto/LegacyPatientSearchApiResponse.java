package com.healsphere.billingdemo.dto;

public class LegacyPatientSearchApiResponse {

    private boolean success;
    private String message;
    private Integer statusCode;
    private LegacyPatientSearchData data;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public LegacyPatientSearchData getData() {
        return data;
    }

    public void setData(LegacyPatientSearchData data) {
        this.data = data;
    }
}