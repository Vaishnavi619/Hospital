package com.example.demo.utility;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.ennums.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Component
public class UserDoctorLinker {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDoctorLinker(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User generateAndLinkUserForDoctor(String doctorName,String email) {

        if (doctorName == null || doctorName.isBlank()) {
            throw new IllegalArgumentException("Doctor name is required");
        }

        String baseUsername =
                doctorName.replaceAll("[^a-zA-Z]", "").toLowerCase();

        String username = generateUniqueUsername(baseUsername);
        String password = baseUsername + "123";

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.DOCTOR);
        user.setEmail(email);
        return userRepository.save(user);
    }


    private String generateUniqueUsername(String baseUsername) {
        int count = 0;
        String username = baseUsername;

        while (userRepository.findByUsername(username).isPresent()) {
            count++;
            username = baseUsername + count;
        }
        return username;
    }
}

