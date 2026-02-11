package com.example.demo.serviceimpl;

import java.time.LocalDate;
import java.util.List;


import com.example.demo.ennums.AppointmentStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.demo.dto.MedicineLineDto;
import com.example.demo.dto.PrescriptionDto;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.Medicine;
import com.example.demo.entity.Patient;
import com.example.demo.entity.Prescription;
import com.example.demo.entity.User;
import com.example.demo.exception.NoDataFoundInDatabaseException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.MedicineRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.PrescriptionRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.DoctorService;
import com.example.demo.service.PatientService;
import com.example.demo.service.PrescriptionService;
import com.example.demo.utility.ResponseStructure;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    private static final String PRESCRIPTION_NOT_FOUND = "Prescription not found";

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicineRepository medicineRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final PatientRepository patientRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PrescriptionServiceImpl(
            PrescriptionRepository prescriptionRepository,
            AppointmentRepository appointmentRepository,
            MedicineRepository medicineRepository,
            DoctorRepository doctorRepository,
            UserRepository userRepository,
            DoctorService doctorService,
            PatientService patientService,
            PatientRepository patientRepository) {

        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicineRepository = medicineRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.patientRepository = patientRepository;
    }

    // ================= SAVE =================

    @Override
    public ResponseEntity<ResponseStructure<Prescription>> savePrescription(
            int appointmentId, PrescriptionDto prescriptionDto) {

        validatePrescriptionDto(prescriptionDto);

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Appointment not found with ID: " + appointmentId));

        Doctor doctor = getLoggedInDoctor();

        Prescription prescription = new Prescription();
        prescription.setDiagnosis(prescriptionDto.getDiagnosis());
        prescription.setDate(
                prescriptionDto.getDate() != null
                        ? prescriptionDto.getDate()
                        : LocalDate.now());
        prescription.setAppointment(appointment);
        prescription.setDoctor(doctor);
        prescription.setPatient(appointment.getPatient());

        enrichMedicineDetails(prescriptionDto.getMedicines());

        try {
            prescription.setMedicinesJson(
                    objectMapper.writeValueAsString(
                            prescriptionDto.getMedicines()));
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to convert medicines list to JSON", e);
        }

        Prescription saved = prescriptionRepository.save(prescription);
        Appointment appt = prescription.getAppointment();

        appt.setStatus(AppointmentStatus.COMPLETED);

        appointmentRepository.save(appt);


        return buildResponse(
                saved,
                "Prescription created successfully",
                HttpStatus.OK);
    }

    // ================= READ =================

    @Override
    public ResponseEntity<ResponseStructure<List<Prescription>>> getAllPrescriptions() {

        List<Prescription> prescriptions = prescriptionRepository.findAll();

        if (prescriptions.isEmpty()) {
            throw new NoDataFoundInDatabaseException(
                    "No prescription data found");
        }

        return buildResponse(
                prescriptions,
                "All prescriptions retrieved successfully",
                HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Prescription>> getPrescriptionById(
            int prescriptionId) {

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() ->
                        new NoDataFoundInDatabaseException(
                                PRESCRIPTION_NOT_FOUND));

        return buildResponse(
                prescription,
                "Prescription retrieved successfully",
                HttpStatus.OK);
    }

    // ================= DELETE =================

    @Override
    public ResponseEntity<ResponseStructure<Prescription>> deletePrescription(
            int prescriptionId) {

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() ->
                        new NoDataFoundInDatabaseException(
                                PRESCRIPTION_NOT_FOUND));

        prescriptionRepository.delete(prescription);

        return buildResponse(
                prescription,
                "Prescription deleted successfully",
                HttpStatus.OK);
    }

    // ================= UPDATE =================

    @Override
    public ResponseEntity<ResponseStructure<Prescription>> updatePrescription(
            int prescriptionId, Prescription updatedPrescription) {

        Prescription existing = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() ->
                        new NoDataFoundInDatabaseException(
                                PRESCRIPTION_NOT_FOUND));

        existing.setDiagnosis(updatedPrescription.getDiagnosis());
        existing.setDate(updatedPrescription.getDate());

        if (updatedPrescription.getMedicinesJson() != null
                && !updatedPrescription.getMedicinesJson().isBlank()) {
            existing.setMedicinesJson(updatedPrescription.getMedicinesJson());
        }

        Prescription saved = prescriptionRepository.save(existing);

        return buildResponse(
                saved,
                "Prescription updated successfully",
                HttpStatus.OK);
    }

    // ================= LOGGED-IN DOCTOR =================

    @Override
    public Doctor getLoggedInDoctor() {

        String username =
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return doctorRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Doctor not found"));
    }

    @Override
    public ResponseEntity<ResponseStructure<List<Prescription>>>
    getPrescriptionsForLoggedInDoctor() {

        Doctor doctor = doctorService.getLoggedInDoctor();
        List<Prescription> prescriptions =
                prescriptionRepository.findByAppointmentDoctor(doctor);

        return buildResponse(
                prescriptions,
                "Prescriptions for logged-in doctor retrieved successfully",
                HttpStatus.OK);
    }

    // ================= LOGGED-IN PATIENT =================

    @Override
    public ResponseEntity<ResponseStructure<List<Prescription>>>
    getPrescriptionsForLoggedInPatient() {

        ResponseEntity<ResponseStructure<Patient>> response =
                patientService.getLoggedInPatient();

        ResponseStructure<Patient> body = response.getBody();

        if (body == null || body.getData() == null) {
            throw new UserNotFoundException("Logged-in patient not found");
        }

        Patient patient = body.getData();

        List<Prescription> prescriptions =
                prescriptionRepository.findByAppointmentPatient(patient);

        return buildResponse(
                prescriptions,
                "Prescriptions for logged-in patient retrieved successfully",
                HttpStatus.OK
        );
    }

    // ================= BY PATIENT =================

    @Override
    public ResponseEntity<ResponseStructure<List<Prescription>>>
    getPrescriptionsByPatient(int patientId) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new UserNotFoundException("Patient not found"));

        List<Prescription> prescriptions =
                prescriptionRepository.findByPatient(patient);

        return buildResponse(
                prescriptions,
                "Prescriptions fetched successfully",
                HttpStatus.OK);
    }

    // ================= HELPERS =================

    private void validatePrescriptionDto(PrescriptionDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException("Prescription data is missing");
        }

        if (dto.getDiagnosis() == null || dto.getDiagnosis().isBlank()) {
            throw new IllegalArgumentException("Diagnosis is required");
        }

        if (dto.getMedicines() == null || dto.getMedicines().isEmpty()) {
            throw new IllegalArgumentException("At least one medicine must be provided");
        }

        // 🔒 NEW VALIDATION: quantity must be present and > 0
        dto.getMedicines().forEach(med -> {

            if (med.getMedicineId() == null) {
                throw new IllegalArgumentException("Medicine selection is required");
            }

            if (med.getQuantity() <= 0) {
                throw new IllegalArgumentException(
                        "Medicine quantity must be greater than zero"
                );
            }
        });
    }


    private void enrichMedicineDetails(List<MedicineLineDto> medicines) {

        for (MedicineLineDto med : medicines) {

            if (med.getMedicineId() != null) {

                Medicine medicine = medicineRepository
                        .findById(med.getMedicineId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Medicine not found with ID: "
                                                + med.getMedicineId()));

                med.setMedicineName(medicine.getName());
                int timesPerDay =
                        (med.isMorning() ? 1 : 0)
                                + (med.isNoon() ? 1 : 0)
                                + (med.isEvening() ? 1 : 0);

                med.setQuantity(timesPerDay * med.getDurationDays());
            }
        }
    }

    private <T> ResponseEntity<ResponseStructure<T>> buildResponse(
            T data, String message, HttpStatus status) {

        ResponseStructure<T> response = new ResponseStructure<>();
        response.setStatuscode(status.value());
        response.setMessage(message);
        response.setData(data);

        return new ResponseEntity<>(response, status);
    }
}
