package com.example.demo.repository;


import com.example.demo.ennums.PackageStatus;
import com.example.demo.entity.HealthPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HealthPackageRepository extends JpaRepository<HealthPackage, Long> {


    List<HealthPackage> findByStatus(PackageStatus status);
}

