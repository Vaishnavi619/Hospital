package com.example.demo.serviceimpl;

import com.example.demo.ennums.AppointmentStatus;
import com.example.demo.ennums.PaymentStatus;
import com.example.demo.ennums.ReviewStatus;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Review;
import com.example.demo.repository.BillRepository;
import com.example.demo.repository.PrescriptionRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.service.ReviewService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final BillRepository billRepository;

    public ReviewServiceImpl(
            ReviewRepository reviewRepository,
            PrescriptionRepository prescriptionRepository,
            BillRepository billRepository
    ) {
        this.reviewRepository = Objects.requireNonNull(reviewRepository);
        this.prescriptionRepository = Objects.requireNonNull(prescriptionRepository);
        this.billRepository = Objects.requireNonNull(billRepository);
    }

    @Override
    public Review submitReview(Review review, Appointment appointment) {

        validateInput(review, appointment);

        checkDuplicateReview(appointment);

        validateEligibility(appointment);

        // 🔥 IMPORTANT LINKS (THIS WAS MISSING)
        review.setAppointment(appointment);
        review.setPatient(appointment.getPatient());
        review.setDoctor(appointment.getDoctor());

        review.setStatus(ReviewStatus.PENDING);
        review.setCreatedAt(LocalDateTime.now());

        return reviewRepository.save(review);
    }



    // ================= PRIVATE METHODS =================

    private void validateInput(Review review, Appointment appointment) {

        if (review == null) {
            throw new IllegalArgumentException("Review cannot be null");
        }

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null");
        }

        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        if (review.getComment() == null || review.getComment().trim().isEmpty()) {
            throw new IllegalArgumentException("Comment cannot be empty");
        }
    }

    private void checkDuplicateReview(Appointment appointment) {

        if (reviewRepository.existsByAppointment(appointment)) {
            throw new IllegalStateException("Review already submitted");
        }
    }

    private void validateEligibility(Appointment appointment) {

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("Appointment not completed yet");
        }

        boolean hasPrescription =
                prescriptionRepository.existsByAppointment(appointment);

        boolean isPaid =
                billRepository.existsByPrescription_AppointmentAndPaymentStatus(
                        appointment,
                        PaymentStatus.PAID
                );

        if (!hasPrescription && !isPaid) {
            throw new IllegalStateException(
                    "Prescription or payment required to submit review"
            );
        }
    }
}
