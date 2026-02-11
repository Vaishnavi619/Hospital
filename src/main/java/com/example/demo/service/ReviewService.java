package com.example.demo.service;

import com.example.demo.entity.Appointment;
import com.example.demo.entity.Review;

/**
 * Service interface for handling patient reviews
 */
public interface ReviewService {

    /**
     * Submit a review for an appointment
     *
     * @param review      Review object
     * @param appointment Appointment related to review
     * @return Saved Review
     *
     * @throws IllegalArgumentException if input is invalid
     * @throws IllegalStateException    if review not allowed
     */
    Review submitReview(Review review, Appointment appointment);

}
