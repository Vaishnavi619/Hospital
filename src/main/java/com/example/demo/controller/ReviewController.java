package com.example.demo.controller;

import java.util.List;
import java.util.Optional;

import com.example.demo.ennums.ReviewStatus;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Review;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.service.ReviewService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "http://localhost:4200")
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewRepository reviewRepository;
    private final AppointmentRepository appointmentRepository;

    // ✅ Constructor Injection (Sonar-safe)
    public ReviewController(
            ReviewService reviewService,
            ReviewRepository reviewRepository,
            AppointmentRepository appointmentRepository
    ) {
        this.reviewService = reviewService;
        this.reviewRepository = reviewRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // =====================================================
    // PATIENT → Submit Review
    // =====================================================
    @PostMapping("/{appointmentId}")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<Object> submitReview(
            @PathVariable int appointmentId,
            @RequestBody Review review
    ) {

        Optional<Appointment> appointmentOpt =
                appointmentRepository.findById(appointmentId);

        if (appointmentOpt.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Appointment not found");
        }

        try {
            Review saved =
                    reviewService.submitReview(
                            review,
                            appointmentOpt.get()
                    );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(saved);

        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ex.getMessage());
        }
    }

    // =====================================================
    // ADMIN → Get ALL reviews
    // =====================================================
    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        return ResponseEntity.ok(reviewRepository.findAll());
    }

    // =====================================================
    // ADMIN → Get only PENDING reviews
    // =====================================================
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<List<Review>> getPendingReviews() {
        return ResponseEntity.ok(
                reviewRepository.findByStatus(ReviewStatus.PENDING)
        );
    }

    // =====================================================
    // HOME PAGE → Get APPROVED reviews only
    // =====================================================
    @GetMapping("/approved")
    public ResponseEntity<List<Review>> getApprovedReviews() {
        return ResponseEntity.ok(
                reviewRepository.findByStatus(ReviewStatus.APPROVED)
        );
    }

    // =====================================================
    // ADMIN → Approve Review
    // =====================================================
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<String> approveReview(@PathVariable int id) {

        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setStatus(ReviewStatus.APPROVED);
        reviewRepository.save(review);

        return ResponseEntity.ok("Review approved successfully");
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<String> rejectReview(@PathVariable int id) {

        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setStatus(ReviewStatus.REJECTED);
        reviewRepository.save(review);

        return ResponseEntity.ok("Review rejected successfully");
    }

}
