package com.example.demo.repository;

import com.example.demo.ennums.ReviewStatus;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Patient;
import com.example.demo.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Integer> {

    boolean existsByAppointment(Appointment appointment);

    List<Review> findByStatus(ReviewStatus status);

    List<Review> findByPatient(Patient patient);
}
