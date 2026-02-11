package com.example.demo.serviceimpl;

import com.example.demo.dto.HealthPackageBookingDto;
import com.example.demo.dto.HealthPackageRequestDto;
import com.example.demo.ennums.BookingStatus;
import com.example.demo.ennums.PackageStatus;
import com.example.demo.entity.HealthPackage;
import com.example.demo.entity.HealthPackageBooking;
import com.example.demo.repository.HealthPackageBookingRepository;
import com.example.demo.repository.HealthPackageRepository;
import com.example.demo.service.HealthPackageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HealthPackageServiceImpl implements HealthPackageService {

    private final HealthPackageRepository healthPackageRepository;
    private final HealthPackageBookingRepository bookingRepository;

    public HealthPackageServiceImpl(
            HealthPackageRepository healthPackageRepository,
            HealthPackageBookingRepository bookingRepository) {
        this.healthPackageRepository = healthPackageRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public HealthPackage addHealthPackage(HealthPackageRequestDto dto) {

        HealthPackage healthPackage = new HealthPackage();
        healthPackage.setPackageName(dto.getPackageName());
        healthPackage.setActualPrice(dto.getActualPrice());
        healthPackage.setOfferPrice(dto.getOfferPrice());
        healthPackage.setTestsIncluded(dto.getTestsIncluded());
        healthPackage.setStatus(PackageStatus.ACTIVE);

        return healthPackageRepository.save(healthPackage);
    }


    @Override
    public List<HealthPackage> getAllActivePackages() {
        return healthPackageRepository.findByStatus(PackageStatus.ACTIVE);
    }


    @Override
    public String bookHealthPackage(HealthPackageBookingDto dto) {

        HealthPackage healthPackage = healthPackageRepository.findById(dto.getHealthPackageId())
                .orElseThrow(() -> new IllegalArgumentException("Health Package not found"));

        HealthPackageBooking booking = new HealthPackageBooking();
        booking.setPatientName(dto.getPatientName());
        booking.setEmail(dto.getEmail());
        booking.setPhone(dto.getPhone());
        booking.setHealthPackage(healthPackage);
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.BOOKED);

        bookingRepository.save(booking);

        return "Health Package booked successfully";
    }

    @Override
    public List<HealthPackageBooking> getAllBookings() {
        return bookingRepository.findAll();
    }

   /* @Override
    public String approveBooking(Long bookingId) {

        HealthPackageBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        booking.setStatus(BookingStatus.BOOKED);
        bookingRepository.save(booking);

        return "Booking approved successfully";
    }*/

   /* @Override
    public String rejectBooking(Long bookingId) {

        HealthPackageBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        booking.setStatus(BookingStatus.REJECTED);
        bookingRepository.save(booking);

        return "Booking rejected successfully";
    }
*/
    @Override
    public String disablePackage(Long packageId) {

        HealthPackage healthPackage = healthPackageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Package not found"));

        healthPackage.setStatus(PackageStatus.INACTIVE);
        healthPackageRepository.save(healthPackage);

        return "Health package disabled successfully";
    }
    @Override
    public List<HealthPackage> getAllPackagesForAdmin() {
        return healthPackageRepository.findAll();
    }

    @Override
    public String enablePackage(Long packageId) {
        HealthPackage pkg = healthPackageRepository.findById(packageId)
                .orElseThrow(() -> new RuntimeException("Package not found"));

        pkg.setStatus(PackageStatus.ACTIVE);
        healthPackageRepository.save(pkg);
        return "Health package enabled successfully";
    }

}
