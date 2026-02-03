package com.example.demo.serviceimpl;


import java.util.List;


import com.example.demo.ennums.Role;
import com.example.demo.entity.Patient;
import com.example.demo.repository.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;
import com.example.demo.exception.NoDataFoundInDatabaseException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import com.example.demo.utility.ResponseStructure;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PatientRepository patientRepository;
    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,PatientRepository patientRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.patientRepository=patientRepository;
    }
    private static final String USER_NOT_FOUND_MSG = "User Not Found";

    @Override
    public ResponseEntity<ResponseStructure<User>> saveUser(User user) {

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("User Added Successfully");
        response.setData(savedUser);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<User>>> getAllUsers() {

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No data Found");
        }

        ResponseStructure<List<User>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.FOUND.value());
        response.setMessage("All User objects found");
        response.setData(users);

        return new ResponseEntity<>(response, HttpStatus.FOUND);
    }
    @Override
    public ResponseEntity<ResponseStructure<User>> getUserById(int userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_FOUND_MSG));

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.FOUND.value());
        response.setMessage("User object found by Id");
        response.setData(user);

        return new ResponseEntity<>(response, HttpStatus.FOUND);
    }

    @Override
    public ResponseEntity<ResponseStructure<User>> deleteUser(int userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_FOUND_MSG));

        userRepository.delete(user);

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("User object deleted by Id");
        response.setData(user);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<User>> updateUser(int userId, User updatedUser) {

        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_FOUND_MSG));

        updatedUser.setUserId(existingUser.getUserId());
        User savedUser = userRepository.save(updatedUser);

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("User object updated by Id");
        response.setData(savedUser);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<User>> registerPatient(User user, Patient patient) {

        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.PATIENT);

        // Save User
        User savedUser = userRepository.save(user);

        // Link Patient
        patient.setUser(savedUser);

        // Save Patient
        patientRepository.save(patient);

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("Patient registered successfully");
        response.setData(savedUser);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

}
