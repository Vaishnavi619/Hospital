package com.example.demo.serviceimpl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import com.example.demo.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.ennums.AppointmentStatus;
import com.example.demo.ennums.Role;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.Patient;
import com.example.demo.entity.User;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AppointmentService;
import com.example.demo.utility.ResponseStructure;

@Service
public class ApppointmentServiceImpl implements AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(ApppointmentServiceImpl.class);

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public ApppointmentServiceImpl(AppointmentRepository appointmentRepository,
                         DoctorRepository doctorRepository,
                         PatientRepository patientRepository,
                         UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> saveAppointment(Appointment appointment) {
        int doctorId = (appointment.getDoctor() != null) ? appointment.getDoctor().getDoctorId() : 0;
        int patientId = (appointment.getPatient() != null) ? appointment.getPatient().getPatientId() : 0;

        logger.info("Saving appointment: doctorId={}, patientId={}", doctorId, patientId);

        if (doctorId == 0 || patientId == 0) {
            logger.error("Doctor ID or Patient ID is missing");
            throw new IllegalArgumentException("Doctor ID and Patient ID must not be null or 0");
        }


        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> {
                    logger.error("Doctor not found with ID: {}", doctorId);
                    return new NoDataFoundInDatabaseException("Doctor not found with ID: " + doctorId);
                });


        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> {
                    logger.error("Patient not found with ID: {}", patientId);
                    return new NoDataFoundInDatabaseException("Patient not found with ID: " + patientId);
                });


        if (appointment.getAppointmentDate() == null || appointment.getStartTime() == null || appointment.getEndTime() == null) {
            logger.error("Appointment date or time is missing");
            throw new IllegalArgumentException("Appointment date, start time, and end time must not be null");
        }

        LocalDate date = appointment.getAppointmentDate();
        LocalTime startTime = appointment.getStartTime();
        LocalTime endTime = appointment.getEndTime();

        if (endTime.isBefore(startTime) || endTime.equals(startTime)) {
            logger.error("Invalid time slot: start={}, end={}", startTime, endTime);
            throw new IllegalArgumentException("End time must be after start time");
        }

        boolean overlapExists = appointmentRepository.existsOverlappingAppointment(doctorId, date, startTime, endTime);
        if (overlapExists) {
            logger.error("Appointment overlaps with an existing one for doctorId={} on date={}", doctorId, date);
            throw new IllegalStateException("Selected time slot is already booked. Please choose another slot.");
        }

        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setStatus(AppointmentStatus.PENDING);



        Appointment savedAppointment = appointmentRepository.save(appointment);

        logger.info("Appointment saved successfully with ID: {}", savedAppointment.getAppointmentId());

        ResponseStructure<Appointment> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("Appointment saved successfully");
        response.setData(savedAppointment);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> getAppointmentById(int appointmentId) {
        logger.info("Fetching appointment with ID: {}", appointmentId);

        Optional<Appointment> optional = appointmentRepository.findById(appointmentId);

        if (optional.isEmpty()) {
            logger.warn("Appointment not found with ID: {}", appointmentId);
            throw new NoDataFoundInDatabaseException("Appointment Not Found");
        }

        Appointment appointment = optional.get();
        logger.info("Appointment found: {}", appointment);

        ResponseStructure<Appointment> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("Appointment object found by ID");
        responseStructure.setData(appointment);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<Appointment>>> getAllAppointments() {
        logger.info("Fetching all appointments...");

        List<Appointment> appointments = appointmentRepository.findAllAppointmentsWithDetails();

        if (appointments.isEmpty()) {
            logger.warn("No appointment data found");
            throw new NoDataFoundInDatabaseException("No Appointment Data Found");
        }

        logger.info("Total appointments found: {}", appointments.size());

        ResponseStructure<List<Appointment>> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("All Appointment objects found");
        responseStructure.setData(appointments);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> deleteAppointmentById(int appointmentId) {
        logger.info("Attempting to delete appointment with ID: {}", appointmentId);

        Optional<Appointment> optional = appointmentRepository.findById(appointmentId);

        if (optional.isEmpty()) {
            logger.warn("Appointment not found for deletion with ID: {}", appointmentId);
            throw new NoDataFoundInDatabaseException("Appointment Not Found");
        }

        Appointment existingAppointment = optional.get();
        appointmentRepository.delete(existingAppointment);

        logger.info("Appointment deleted successfully with ID: {}", appointmentId);

        ResponseStructure<Appointment> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("Appointment deleted successfully");
        responseStructure.setData(existingAppointment);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> updateAppointment(
            int appointmentId,
            Appointment updatedAppointment) {

        logger.info("Updating appointment with ID: {}", appointmentId);

        Appointment existingAppointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> {
                    logger.warn("Appointment not found for update with ID: {}", appointmentId);
                    return new NoDataFoundInDatabaseException("Appointment Not Found");
                });

        // ✅ Update date
        if (updatedAppointment.getAppointmentDate() != null) {
            existingAppointment.setAppointmentDate(updatedAppointment.getAppointmentDate());
        }

        // ✅ Update start & end time (THIS WAS MISSING)
        if (updatedAppointment.getStartTime() != null) {
            existingAppointment.setStartTime(updatedAppointment.getStartTime());
        }

        if (updatedAppointment.getEndTime() != null) {
            existingAppointment.setEndTime(updatedAppointment.getEndTime());
        }

        // ✅ Update reason
        if (updatedAppointment.getReason() != null) {
            existingAppointment.setReason(updatedAppointment.getReason());
        }

        Appointment savedAppointment = appointmentRepository.save(existingAppointment);

        logger.info("Appointment updated successfully: {}", savedAppointment.getAppointmentId());
        logger.info("StartTime: {}", updatedAppointment.getStartTime());
        logger.info("EndTime: {}", updatedAppointment.getEndTime());

        ResponseStructure<Appointment> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Appointment updated successfully");
        response.setData(savedAppointment);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public List<Appointment> getAppointmentsByDoctor(Doctor doctor) {

        return appointmentRepository
                .findByDoctorAndStatusNot(doctor, AppointmentStatus.CANCELLED);
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> updateAppointmentStatus(
            int appointmentId,
            AppointmentStatus status) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        // ✅ If approving, auto-reject conflicts
        if (status == AppointmentStatus.APPROVED) {

            int doctorId = appointment.getDoctor().getDoctorId();
            LocalDate date = appointment.getAppointmentDate();
            LocalTime time = appointment.getAppointmentTime();

            // Find all requests for same slot
            List<Appointment> conflicts =
                    appointmentRepository
                            .findByDoctorDoctorIdAndAppointmentDateAndAppointmentTime(
                                    doctorId, date, time);

            for (Appointment a : conflicts) {

                // Skip current appointment
                if (a.getAppointmentId() == appointmentId) {
                    continue;
                }

                // Reject only PENDING ones
                if (a.getStatus() == AppointmentStatus.PENDING) {
                    a.setStatus(AppointmentStatus.REJECTED);
                }
            }

            appointmentRepository.saveAll(conflicts);
        }

        // ✅ Update selected appointment
        appointment.setStatus(status);

        Appointment updated = appointmentRepository.save(appointment);

        ResponseStructure<Appointment> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Appointment status updated to " + status);
        structure.setData(updated);

        return ResponseEntity.ok(structure);
    }


    @Override
    public Appointment cancelAppointment(int appointmentId, int loggedInUserId) {

        // 1. Fetch the appointment or throw custom exception
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found with ID: " + appointmentId));

        // 2. Fetch the user performing the action
        User loggedUser = userRepository.findById(loggedInUserId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + loggedInUserId));

        boolean canCancel = false;

        // 3. Role-based authorization check
        // Patient check: Ensure the patient is cancelling their own record
        if (loggedUser.getRole() == Role.PATIENT) {
            if (appointment.getPatient() != null &&
                    appointment.getPatient().getUser() != null &&
                    appointment.getPatient().getUser().getUserId() == loggedInUserId) {
                canCancel = true;
            }
        }
        // Admin check: Admins and SuperAdmins have global override
        else if (loggedUser.getRole() == Role.ADMIN || loggedUser.getRole() == Role.SUPER_ADMIN) {
            canCancel = true;
        }

        if (!canCancel) {
            throw new UnauthorizedActionException("You are not authorized to cancel this appointment");
        }

        // 4. Prevent double-cancellation
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new AppointmentAlreadyCancelledException("Appointment is already cancelled");
        }

        // 5. Update Status and Persist
        // Changing status to CANCELLED allows getAvailableSlots to reclaim this time slot
        appointment.setStatus(AppointmentStatus.CANCELLED);

        // Save the updated entity back to the database
        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getPendingAppointments() {
        return appointmentRepository.findByStatus(AppointmentStatus.PENDING);
    }



}
