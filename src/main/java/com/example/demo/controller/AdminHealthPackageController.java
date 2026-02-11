package com.example.demo.controller;

import com.example.demo.dto.HealthPackageRequestDto;
import com.example.demo.entity.HealthPackage;
import com.example.demo.entity.HealthPackageBooking;
import com.example.demo.service.HealthPackageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/health-packages")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminHealthPackageController {

    private final HealthPackageService healthPackageService;

    public AdminHealthPackageController(HealthPackageService healthPackageService) {
        this.healthPackageService = healthPackageService;
    }

    @GetMapping("/bookings")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','RECEPTIONIST')")
    public ResponseEntity<List<HealthPackageBooking>> getAllBookings() {
        return ResponseEntity.ok(healthPackageService.getAllBookings());
    }

  /*  @PutMapping("/approve/{bookingId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<String> approveBooking(
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                healthPackageService.approveBooking(bookingId));
    }

    @PutMapping("/reject/{bookingId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<String> rejectBooking(
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                healthPackageService.rejectBooking(bookingId));
    }*/

    @PutMapping("/disable/{packageId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<String> disablePackage(
            @PathVariable Long packageId) {

        return ResponseEntity.ok(
                healthPackageService.disablePackage(packageId));
    }
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<String> createHealthPackage(
            @RequestBody HealthPackageRequestDto dto) {

        healthPackageService.addHealthPackage(dto);
        return ResponseEntity.ok("Health package created successfully");
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<List<HealthPackage>> getAllPackagesForAdmin() {
        return ResponseEntity.ok(
                healthPackageService.getAllPackagesForAdmin()
        );
    }



    // ✅ ADMIN: Enable package
    @PutMapping("/enable/{packageId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<String> enablePackage(
            @PathVariable Long packageId) {

        return ResponseEntity.ok(
                healthPackageService.enablePackage(packageId)
        );
    }

}
