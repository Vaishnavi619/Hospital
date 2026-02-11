package com.example.demo.dto;


import java.util.List;

public class HealthPackageRequestDto {

    private String packageName;
    private Double actualPrice;
    private Double offerPrice;
    private List<String> testsIncluded;

    public String getPackageName() {
        return packageName;
    }

    public Double getActualPrice() {
        return actualPrice;
    }

    public Double getOfferPrice() {
        return offerPrice;
    }

    public List<String> getTestsIncluded() {
        return testsIncluded;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public void setActualPrice(Double actualPrice) {
        this.actualPrice = actualPrice;
    }

    public void setOfferPrice(Double offerPrice) {
        this.offerPrice = offerPrice;
    }

    public void setTestsIncluded(List<String> testsIncluded) {
        this.testsIncluded = testsIncluded;
    }
}
