//package com.example.demo.utility;
//
//import jakarta.persistence.PostPersist;
//import jakarta.persistence.PostUpdate;
//import com.example.demo.entity.User;
//import com.example.demo.entity.Patient;
//import com.example.demo.entity.Doctor;
//import com.example.demo.ennums.Role;
//import com.example.demo.repository.PatientRepository;
//import com.example.demo.repository.DoctorRepository;
//
//public class UserRoleListener {
//
//    @PostPersist
//    @PostUpdate
//    public void handleUserRoleSync(User user) {
//        PatientRepository patientRepo = BeanUtil.getBean(PatientRepository.class);
//        DoctorRepository doctorRepo = BeanUtil.getBean(DoctorRepository.class);
//
//        // Merged: Check role AND existence in one statement
//        if (Role.PATIENT.equals(user.getRole()) && !patientRepo.existsByUser(user)) {
//            Patient newPatient = new Patient();
//            newPatient.setUser(user);
//            newPatient.setFullName(user.getUsername());
//            newPatient.setEmail(user.getEmail());
//            patientRepo.save(newPatient);
//        }
//        // Merged: Check role AND existence in one statement
//        else if (Role.DOCTOR.equals(user.getRole()) && !doctorRepo.existsByUser(user)) {
//            Doctor newDoctor = new Doctor();
//            newDoctor.setUser(user);
//            newDoctor.setDoctorName(user.getUsername());
//            newDoctor.setEmail(user.getEmail());
//            doctorRepo.save(newDoctor);
//        }
//    }
//}