package com.example.demo.entity;


import com.example.demo.ennums.PackageStatus;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "health_packages")
public class HealthPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String packageName;

    @Column(nullable = false)
    private Double actualPrice;

    @Column(nullable = false)
    private Double offerPrice;

    @ElementCollection
    @CollectionTable(
            name = "health_package_tests",
            joinColumns = @JoinColumn(name = "health_package_id")
    )
    @Column(name = "test_name", nullable = false)
    private List<String> testsIncluded;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PackageStatus status;

    // ✅ getters & setters
    public Long getId() {
        return id;
    }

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



    public void setId(Long id) {
        this.id = id;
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

    public PackageStatus getStatus() {
        return status;
    }

    public void setStatus(PackageStatus status) {
        this.status = status;
    }
}
