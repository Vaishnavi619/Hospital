package com.example.demo.kafka;
import com.example.demo.dto.PatientDto;
import com.example.demo.ennums.Role;
import com.example.demo.entity.Patient;

import com.example.demo.entity.User;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PatientConsumer {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final Logger logger =
            LoggerFactory.getLogger(PatientConsumer.class);

    public PatientConsumer(PatientRepository patientRepository,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public void consume(PatientDto dto) {

        logger.info("Consuming patient from Kafka: {}", dto.getFullName());

        Optional<Patient> existingPatient =
                patientRepository.findByPhone(dto.getPhone());

        if (existingPatient.isPresent()) {
            logger.warn("Duplicate patient found with phone: {}", dto.getPhone());
            return;
        }

        Optional<User> existingUser =
                userRepository.findByEmail(dto.getEmail());

        if (existingUser.isPresent()) {
            logger.warn("Duplicate user found with email: {}", dto.getEmail());
            return;
        }

        String baseUsername =
                dto.getFullName().replaceAll("[^a-zA-Z]", "").toLowerCase();
        String uniqueUsername =
                generateUniqueUsername(baseUsername);
        String password = baseUsername + "123";

        User user = new User();
        user.setUsername(uniqueUsername);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.PATIENT);
        user.setEmail(dto.getEmail());

        userRepository.save(user);

        Patient patient = new Patient();
        patient.setFullName(dto.getFullName());
        patient.setAge(dto.getAge());
        patient.setGender(dto.getGender());
        patient.setPhone(dto.getPhone());
        patient.setAddress(dto.getAddress());
        patient.setRegisteredDate(dto.getRegisteredDate());
        patient.setUser(user);

        patientRepository.save(patient);

        logger.info("Patient saved successfully: {}", dto.getFullName());
    }


    private String generateUniqueUsername(String baseUsername) {
        String username = baseUsername;
        int count = 0;
        while (userRepository.findByUsername(username).isPresent()) {
            count++;
            username = baseUsername + count;
        }
        return username;
    }
}
