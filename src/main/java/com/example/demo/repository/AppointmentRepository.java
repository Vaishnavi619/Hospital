package com.example.demo.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.ennums.AppointmentStatus;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.Patient;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    // Fetches appointments with joined doctor/patient details
    @Query("SELECT a FROM Appointment a JOIN FETCH a.doctor JOIN FETCH a.patient")
    List<Appointment> findAllAppointmentsWithDetails();

    boolean existsByDoctorDoctorId(int doctorId);

    List<Appointment> findByDoctor(Doctor doctor);

    List<Appointment> findByPatient(Patient patient);

    @Query("SELECT FUNCTION('MONTHNAME', a.appointmentDate), COUNT(a) " +
            "FROM Appointment a GROUP BY FUNCTION('MONTHNAME', a.appointmentDate)")
    List<Object[]> countAppointmentsPerMonth();

    /**
     * ✅ CRITICAL FOR RECLAIMING SLOTS:
     * This query checks for overlaps but ignores CANCELLED appointments.
     * If an appointment was cancelled, it no longer blocks the time.
     */
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
            "FROM Appointment a " +
            "WHERE a.doctor.doctorId = :doctorId " +
            "AND a.appointmentDate = :date " +
            "AND a.status = com.example.demo.ennums.AppointmentStatus.APPROVED " +
            "AND (a.appointmentTime < :endTime AND a.appointmentTime >= :startTime)")
    boolean existsOverlappingAppointment(
            @Param("doctorId") int doctorId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );



    @Query("SELECT a.appointmentTime FROM Appointment a " +
            "WHERE a.doctor.doctorId = :doctorId " +
            "AND a.appointmentDate = :date " +
            "AND a.status = com.example.demo.ennums.AppointmentStatus.APPROVED")
    List<LocalTime> findBookedTimeSlots(
            @Param("doctorId") int doctorId,
            @Param("date") LocalDate date
    );


    /**
     * ✅ DYNAMIC FILTER:
     * Used by the getAvailableSlots service to ignore CANCELLED rows.
     */
    List<Appointment> findByDoctorDoctorIdAndAppointmentDateAndStatus(
            int doctorId,
            LocalDate date,
            AppointmentStatus status);


    /**
     * ✅ DOUBLE-BOOKING GUARD:
     * Ensures a patient cannot book a slot that is already occupied by someone else.
     */
    boolean existsByDoctorDoctorIdAndAppointmentDateAndAppointmentTimeAndStatus(
            int doctorId,
            LocalDate date,
            LocalTime time,
            AppointmentStatus status);


    List<Appointment> findByDoctorDoctorIdAndAppointmentDate(int doctorId, LocalDate appointmentDate);

    Optional<Appointment> findByDoctorAndAppointmentDateAndAppointmentTimeAndStatus(
            Doctor doctor, LocalDate appointmentDate, LocalTime appointmentTime, AppointmentStatus status);

    List<Appointment> findByDoctorAndStatusNot(Doctor doctor, AppointmentStatus status);
    List<Appointment> findByPatientAndStatusNot(Patient patient, AppointmentStatus status);
    List<Appointment> findByStatus(AppointmentStatus status);
    List<Appointment> findByDoctorDoctorIdAndAppointmentDateAndAppointmentTime(
            int doctorId,
            LocalDate date,
            LocalTime time);

    List<Appointment> findByAppointmentDateBeforeAndStatus(
            LocalDate date,
            AppointmentStatus status
    );


}