package com.example.demo.controller;

import com.example.demo.dto.PatientRegisterDto;
import com.example.demo.ennums.Role;
import com.example.demo.entity.OtpVerification;
import com.example.demo.entity.Patient;
import com.example.demo.entity.User;
import com.example.demo.exception.EmailNotRegisteredException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.jwt.config.JwtService;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.OtpVerificationRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.EmailService;

import com.example.demo.service.UserService;
import com.example.demo.utility.ResponseStructure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private static final Random RANDOM = new Random();

    private static final String MESSAGE_KEY = "message";

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final OtpVerificationRepository otpVerificationRepository;
    private final EmailService emailService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserService userService;
    public AuthController(
            JwtService jwtService,
            UserRepository userRepository,
            OtpVerificationRepository otpVerificationRepository,
            EmailService emailService,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,UserService userService
    ) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.otpVerificationRepository = otpVerificationRepository;
        this.emailService = emailService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.userService=userService;
    }

    // ========================= LOGIN =========================

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginWithEmail(
            @RequestBody Map<String, String> request) {

        String email = request.get("email");

        userRepository.findByEmail(email)
                .orElseThrow(() -> new EmailNotRegisteredException("Email not registered"));

        String otp = String.valueOf(RANDOM.nextInt(900000) + 100000);
        logger.info("Generated OTP for {}: {}", email, otp);

        OtpVerification otpVerification = otpVerificationRepository
                .findByEmail(email)
                .orElse(new OtpVerification());

        otpVerification.setEmail(email);
        otpVerification.setOtp(otp);
        otpVerification.setTimestamp(LocalDateTime.now());
        otpVerificationRepository.save(otpVerification);

        emailService.sendOtpEmail(email, otp);

        Map<String, String> response = new HashMap<>();
        response.put(MESSAGE_KEY, "OTP has been sent to your email address.");

        return ResponseEntity.ok(response);
    }

    // ========================= VERIFY OTP =========================

    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, Object>> verifyOtp(
            @RequestBody Map<String, String> request) {

        String email = request.get("email");
        String otp = request.get("otp");

        Optional<OtpVerification> otpEntry = otpVerificationRepository.findByEmail(email);

        if (otpEntry.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(MESSAGE_KEY, "No OTP generated for this email."));
        }

        if (!otpEntry.get().getOtp().equals(otp)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(MESSAGE_KEY, "Incorrect OTP. Please try again."));
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found."));

        String token = jwtService.generateToken(user);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("role", user.getRole().name());

        if ("PATIENT".equals(user.getRole().name())) {
            patientRepository.findByUser(user)
                    .ifPresent(patient ->
                            response.put("patientId", patient.getPatientId()));
        }

        if ("DOCTOR".equals(user.getRole().name())) {
            doctorRepository.findByUser(user)
                    .ifPresent(doctor ->
                            response.put("doctorId", doctor.getDoctorId()));
        }

        return ResponseEntity.ok(response);
    }
    @PostMapping("/register-patient")
    public ResponseEntity<ResponseStructure<User>> registerPatient(
            @RequestBody PatientRegisterDto dto) {

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setEmail(dto.getEmail());
        user.setRole(Role.PATIENT);

        Patient patient = new Patient();
        patient.setFullName(dto.getFullName());
        patient.setAge(dto.getAge());
        patient.setGender(dto.getGender());
        patient.setPhone(dto.getPhone());
        patient.setAddress(dto.getAddress());
        patient.setRegisteredDate(LocalDate.now());

        return userService.registerPatient(user, patient);
    }

}
