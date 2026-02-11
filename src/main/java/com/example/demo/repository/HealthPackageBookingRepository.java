package com.example.demo.repository;

import com.example.demo.entity.HealthPackageBooking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthPackageBookingRepository
        extends JpaRepository<HealthPackageBooking, Long> {
}
