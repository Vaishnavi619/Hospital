package com.example.demo.controller;

import com.example.demo.dto.HealthPackageBookingDto;
import com.example.demo.dto.HealthPackageRequestDto;
import com.example.demo.entity.HealthPackage;
import com.example.demo.service.HealthPackageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/health-packages")
@CrossOrigin(origins = "http://localhost:4200")
public class HealthPackageController {

    private final HealthPackageService healthPackageService;

    public HealthPackageController(HealthPackageService healthPackageService) {
        this.healthPackageService = healthPackageService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<HealthPackage> addPackage(
            @RequestBody HealthPackageRequestDto dto) {

        return ResponseEntity.ok(healthPackageService.addHealthPackage(dto));
    }

    @GetMapping
    public ResponseEntity<List<HealthPackage>> getAllPackages() {
        return ResponseEntity.ok(healthPackageService.getAllActivePackages());
    }

    @PostMapping("/book")
    public ResponseEntity<String> bookPackage(
            @RequestBody HealthPackageBookingDto dto) {

        return ResponseEntity.ok(
                healthPackageService.bookHealthPackage(dto)
        );
    }

}
