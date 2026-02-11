package com.example.demo.dto;


public class HealthPackageBookingDto {

    private String patientName;
    private String email;
    private String phone;
    private Long healthPackageId;

    public String getPatientName() {
        return patientName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public Long getHealthPackageId() {
        return healthPackageId;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setHealthPackageId(Long healthPackageId) {
        this.healthPackageId = healthPackageId;
    }
}
