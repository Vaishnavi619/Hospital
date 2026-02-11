package com.example.demo.service;

import com.example.demo.dto.HealthPackageBookingDto;
import com.example.demo.dto.HealthPackageRequestDto;
import com.example.demo.entity.HealthPackage;
import com.example.demo.entity.HealthPackageBooking;

import java.util.List;

public interface HealthPackageService {

    HealthPackage addHealthPackage(HealthPackageRequestDto dto);

    List<HealthPackage> getAllActivePackages();

    String bookHealthPackage(HealthPackageBookingDto dto);
    List<HealthPackageBooking> getAllBookings();

    List<HealthPackage> getAllPackagesForAdmin();
    String enablePackage(Long packageId);


    String disablePackage(Long packageId);
}
