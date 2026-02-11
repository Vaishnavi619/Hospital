package com.example.demo.utility;


import com.example.demo.ennums.AppointmentStatus;
import com.example.demo.entity.Appointment;
import com.example.demo.repository.AppointmentRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component   // ✅ IMPORTANT
public class AppointmentStatusScheduler {

    private final AppointmentRepository appointmentRepository;

    // Constructor Injection (Sonar-safe)
    public AppointmentStatusScheduler(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Runs every hour
     * Marks past APPROVED appointments as COMPLETED
     */
    @Scheduled(cron = "0 0 * * * *")
    public void markCompletedAppointments() {

        LocalDate today = LocalDate.now();

        List<Appointment> appointments =
                appointmentRepository
                        .findByAppointmentDateBeforeAndStatus(
                                today,
                                AppointmentStatus.APPROVED
                        );

        if (appointments.isEmpty()) {
            return;
        }

        for (Appointment appointment : appointments) {
            appointment.setStatus(AppointmentStatus.COMPLETED);
        }

        appointmentRepository.saveAll(appointments);
    }
}
