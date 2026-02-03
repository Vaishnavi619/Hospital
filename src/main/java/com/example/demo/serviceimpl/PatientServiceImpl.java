package com.example.demo.serviceimpl;

import java.util.List;
import java.util.Optional;


import com.example.demo.ennums.AppointmentStatus;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.PatientDto;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Patient;
import com.example.demo.entity.PatientIndex;
import com.example.demo.entity.User;
import com.example.demo.exception.NoDataFoundInDatabaseException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.PatientSearchRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.PatientService;
import com.example.demo.utility.CSVHelper;
import com.example.demo.utility.ResponseStructure;
import com.example.demo.utility.UserPatientLinker;
import org.slf4j.LoggerFactory;
@Service
public class PatientServiceImpl implements PatientService{
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    private final UserPatientLinker userPatientLinker;
    private final PatientSearchRepository patientSearchRepository;
    private final KafkaTemplate<String, PatientDto> patientKafkaTemplate;
    private final AppointmentRepository appointmentRepository;
    private static final Logger logger =
            LoggerFactory.getLogger(PatientServiceImpl.class);

    public PatientServiceImpl(
            PatientRepository patientRepository,
            UserRepository userRepository,
            UserPatientLinker userPatientLinker,
            PatientSearchRepository patientSearchRepository,
            KafkaTemplate<String, PatientDto> patientKafkaTemplate,
            AppointmentRepository appointmentRepository) {

        this.patientRepository = patientRepository;
        this.userRepository = userRepository;

        this.userPatientLinker = userPatientLinker;
        this.patientSearchRepository = patientSearchRepository;
        this.patientKafkaTemplate = patientKafkaTemplate;
        this.appointmentRepository = appointmentRepository;
    }
	private static final String TOPIC = "bulk-patient-topic";

    @Override
    public ResponseEntity<ResponseStructure<Patient>> savePatient(PatientDto patientDto) {
        Patient patient = new Patient();
        patient.setFullName(patientDto.getFullName());
        patient.setAge(patientDto.getAge());
        patient.setGender(patientDto.getGender());
        patient.setPhone(patientDto.getPhone());
        patient.setAddress(patientDto.getAddress());
        patient.setRegisteredDate(patientDto.getRegisteredDate());

        // Generate a clean email if not provided
        String cleanedName = patientDto.getFullName().replaceAll("[^a-zA-Z]", "").toLowerCase();
        String email = (patientDto.getEmail() != null && !patientDto.getEmail().isEmpty())
                ? patientDto.getEmail()
                : cleanedName + "@gmail.com";
        patient.setEmail(email);

        // 1. Generate and link the User
        // Ensure userPatientLinker persists the User or returns a managed User entity
        User user = userPatientLinker.generateAndLinkUserForPatient(patient, email);

        // 2. Explicitly establish the bidirectional link
        patient.setUser(user);

        // 3. Save the Patient (This will now have the correct user_id foreign key)
        Patient savedPatient = patientRepository.save(patient);

        // Index in Elasticsearch
        PatientIndex index = new PatientIndex();
        index.setId(String.valueOf(savedPatient.getPatientId()));
        index.setFullName(savedPatient.getFullName());
        index.setAge(savedPatient.getAge());
        index.setGender(savedPatient.getGender());
        index.setPhone(savedPatient.getPhone());
        index.setAddress(savedPatient.getAddress());
        index.setRegisteredDate(savedPatient.getRegisteredDate().toString());
        index.setEmail(savedPatient.getEmail());

        try {
            patientSearchRepository.save(index);
        } catch (Exception e) {
            logger.error("Failed to index patient in Elasticsearch for PatientId={}", savedPatient.getPatientId(), e);
        }

        ResponseStructure<Patient> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("✅ Patient registered successfully and linked to User account");
        response.setData(savedPatient);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }



    @Override
    public ResponseEntity<ResponseStructure<List<Patient>>> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();

        if (patients.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No data Found");
        }

        ResponseStructure<List<Patient>> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("All Patients objects found");
        responseStructure.setData(patients);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Patient>> getPatientById(int patientId) {
        Optional<Patient> optional = patientRepository.findById(patientId);

        if (optional.isEmpty()) {
            throw new UserNotFoundException("Patient Not Found");
        }

        Patient patient = optional.get();

        ResponseStructure<Patient> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("Patient object found by Id");
        responseStructure.setData(patient);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Patient>> deletePatientById(int patientId) {
        Optional<Patient> optional = patientRepository.findById(patientId);

        if (optional.isEmpty()) {
            throw new UserNotFoundException("Patient Not Found");
        }

        Patient existingPatient = optional.get();
        patientRepository.delete(existingPatient);

        ResponseStructure<Patient> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("Patient object deleted by Id");
        responseStructure.setData(existingPatient);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }

    @Override
	public ResponseEntity<ResponseStructure<Patient>> updatePatient(int patientId, Patient updatedPatient) {
		Optional<Patient> optional = patientRepository.findById(patientId);

		if (optional.isEmpty()) {
		
			ResponseStructure<Patient> responseStructure = new ResponseStructure<>();
			responseStructure.setStatuscode(HttpStatus.OK.value());
			responseStructure.setMessage("Patient not found");
			responseStructure.setData(null);
			return new ResponseEntity<>(responseStructure, HttpStatus.OK);
		} else {
			Patient existingPatient = optional.get();

			existingPatient.setFullName(updatedPatient.getFullName());
			existingPatient.setAge(updatedPatient.getAge());
			existingPatient.setGender(updatedPatient.getGender());
			existingPatient.setPhone(updatedPatient.getPhone());
			existingPatient.setAddress(updatedPatient.getAddress());

			Patient savedPatient = patientRepository.save(existingPatient);


			ResponseStructure<Patient> responseStructure = new ResponseStructure<>();
			responseStructure.setStatuscode(HttpStatus.OK.value());
			responseStructure.setMessage("Patient updated successfully");
			responseStructure.setData(savedPatient);

			return ResponseEntity.ok(responseStructure);
		}
	}
	@Override
	public ResponseEntity<ResponseStructure<Patient>> getLoggedInPatient() {
	    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	    String username = auth.getName();

	    User user = userRepository.findByUsername(username)
	            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

	    Patient patient = patientRepository.findByUser(user)
	            .orElseThrow(() -> new RuntimeException("Patient not found for this user"));

	    ResponseStructure<Patient> responseStructure = new ResponseStructure<>();
	    responseStructure.setStatuscode(HttpStatus.OK.value());
	    responseStructure.setMessage("Logged-in patient fetched successfully");
	    responseStructure.setData(patient);

	    return new ResponseEntity<>(responseStructure, HttpStatus.OK);
	}

    @Override
    public ResponseEntity<ResponseStructure<List<Appointment>>> getLoggedInPatientAppointments() {

        ResponseEntity<ResponseStructure<Patient>> response = getLoggedInPatient();

        ResponseStructure<Patient> body = response.getBody();
        if (body == null || body.getData() == null) {
            throw new UserNotFoundException("Logged-in patient not found");
        }

        Patient patient = body.getData();

        // ✅ Fetch ONLY non-cancelled appointments
        List<Appointment> appointments =
                appointmentRepository.findByPatientAndStatusNot(
                        patient,
                        AppointmentStatus.CANCELLED
                );

        ResponseStructure<List<Appointment>> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("Active appointments for logged-in patient");
        responseStructure.setData(appointments);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }


    @Override
	public ResponseEntity<ResponseStructure<String>> saveBulkPatients(MultipartFile file) {
	    List<Patient> patients = CSVHelper.parseCSV(file);

	    int sentCount = 0;
	    int duplicateCount = 0;

	    for (Patient patient : patients) {
	        Optional<Patient> existing = patientRepository.findByPhone(patient.getPhone());
	        if (existing.isPresent()) {
	            duplicateCount++;
	            continue;
	        }

	        PatientDto dto = new PatientDto();
	        dto.setFullName(patient.getFullName());
	        dto.setAge(patient.getAge());
	        dto.setGender(patient.getGender());
	        dto.setPhone(patient.getPhone());
	        dto.setAddress(patient.getAddress());
	        dto.setRegisteredDate(patient.getRegisteredDate());
	        dto.setEmail(patient.getEmail());

	  
	        patientKafkaTemplate.send(TOPIC, dto);
	        sentCount++;
	    }

	 
	    String message = "📦 Kafka upload: " + sentCount + " patient(s) sent.";
	    if (duplicateCount > 0) {
	        message += " ❗ " + duplicateCount + " duplicate(s) skipped.";
	    }

	    ResponseStructure<String> responseStructure = new ResponseStructure<>();
	    responseStructure.setStatuscode(HttpStatus.OK.value());
	    responseStructure.setMessage("Bulk upload via Kafka");
	    responseStructure.setData(message);

	    return new ResponseEntity<>(responseStructure, HttpStatus.OK);
	}





}



