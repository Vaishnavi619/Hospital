package com.example.demo.serviceimpl;


import com.example.demo.dto.AppointmentBookingDto;
import com.example.demo.dto.AvailableSlotDto;
import com.example.demo.dto.SomeDoctorSummaryDto;
import com.example.demo.ennums.AppointmentStatus;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.DoctorAvailability;
import com.example.demo.entity.Patient;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorAvailabilityRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.service.AppointmentBookingService;
import com.example.demo.utility.ResponseStructure;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AppointmentBookingServiceImpl implements AppointmentBookingService {

    private final DoctorRepository doctorRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private static final Duration SLOT_DURATION = Duration.ofMinutes(30);
    @Autowired
    public AppointmentBookingServiceImpl(
            DoctorRepository doctorRepository,
            DoctorAvailabilityRepository availabilityRepository,
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository) {

        this.doctorRepository = doctorRepository;
        this.availabilityRepository = availabilityRepository;
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
    }
    @Override
    public ResponseEntity<ResponseStructure<List<AvailableSlotDto>>> getAvailableSlots(int doctorId, LocalDate date) {
        doctorRepository.findById(doctorId).orElseThrow(() -> new RuntimeException("Doctor not found"));

        DayOfWeek dow = date.getDayOfWeek();
        List<DoctorAvailability> windows = availabilityRepository.findByDoctorDoctorIdAndDayOfWeek(doctorId, dow);

        List<LocalTime> candidateSlots = new ArrayList<>();
        for (DoctorAvailability w : windows) {
            LocalTime cur = w.getStartTime().withSecond(0).withNano(0); // ✅ Normalize
            LocalTime end = w.getEndTime().withSecond(0).withNano(0);

            while (!cur.isAfter(end.minus(SLOT_DURATION))) {
                candidateSlots.add(cur);
                cur = cur.plus(SLOT_DURATION);
            }
        }

        // ✅ FETCH: Exclude CANCELLED status so they are NOT "occupied"
        List<Appointment> activeAppointments = appointmentRepository
                .findByDoctorDoctorIdAndAppointmentDateAndStatusNot(doctorId, date, AppointmentStatus.CANCELLED);

        // ✅ MAP: Normalize occupied times to HH:mm for an exact match
        Set<LocalTime> occupiedTimes = activeAppointments.stream()
                .map(Appointment::getAppointmentTime)
                .filter(Objects::nonNull)
                .map(t -> t.withSecond(0).withNano(0))
                .collect(Collectors.toSet());

        // ✅ FILTER: If status was CANCELLED, it's NOT in occupiedTimes, so it stays AVAILABLE
        List<AvailableSlotDto> available = candidateSlots.stream()
                .distinct()
                .sorted()
                .filter(t -> !occupiedTimes.contains(t))
                .map(t -> {
                    AvailableSlotDto s = new AvailableSlotDto();
                    s.setSlot(t.toString());
                    s.setSlotTime(t.toString());
                    s.setDisplay(t.format(DateTimeFormatter.ofPattern("hh:mm a")).toLowerCase());
                    return s;
                })
                .toList();

        ResponseStructure<List<AvailableSlotDto>> r = new ResponseStructure<>();
        r.setStatuscode(HttpStatus.OK.value());
        r.setData(available);
        return new ResponseEntity<>(r, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<SomeDoctorSummaryDto>>> getDoctorsWithSlots() {
        List<Doctor> doctors = doctorRepository.findAll();

        List<SomeDoctorSummaryDto> list = new ArrayList<>();

        LocalDate today = LocalDate.now();
        DayOfWeek todayDay = today.getDayOfWeek();

        for (Doctor doctor : doctors) {

            // Fetch doctor availability
            List<DoctorAvailability> availabilityList =
                    availabilityRepository.findByDoctorDoctorId(doctor.getDoctorId());

            // Filter ONLY today's availability
            List<DoctorAvailability> todaysAvailability = availabilityList.stream()
                    .filter(a -> a.getDayOfWeek().equals(todayDay))
                    .toList();

            List<AvailableSlotDto> slots = new ArrayList<>();

            for (DoctorAvailability d : todaysAvailability) {
            	slots.addAll(generateSlots(d.getStartTime(), d.getEndTime()));

            }

            // Create response DTO
            SomeDoctorSummaryDto dto = new SomeDoctorSummaryDto();
            dto.setDoctorId(doctor.getDoctorId());
            dto.setDoctorName(doctor.getDoctorName());
            dto.setSpecialization(doctor.getSpecialization());
            dto.setTodayAvailableSlots(slots);

            list.add(dto);
        }

        ResponseStructure<List<SomeDoctorSummaryDto>> structure = new ResponseStructure<>();
        structure.setStatuscode(200);
        structure.setMessage("Doctors fetched");
        structure.setData(list);

        return ResponseEntity.ok(structure);
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> bookAppointment(AppointmentBookingDto dto) {

        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new NoSuchElementException("Patient not found"));

        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new NoSuchElementException("Doctor not found"));

        LocalDate date = LocalDate.parse(dto.getAppointmentDate());
        LocalTime time = LocalTime.parse(dto.getAppointmentTime());

        DayOfWeek dow = date.getDayOfWeek();
        List<DoctorAvailability> windows =
                availabilityRepository.findByDoctorDoctorIdAndDayOfWeek(doctor.getDoctorId(), dow);

        boolean withinWindow = windows.stream()
                .anyMatch(w -> !time.isBefore(w.getStartTime())
                        && !time.isAfter(w.getEndTime().minus(SLOT_DURATION)));

        if (!withinWindow) {
            throw new IllegalArgumentException("Selected time is outside doctor's availability");
        }

        // 1. Check for ACTIVE appointments (Not Cancelled) to prevent double booking
        boolean existsActive = appointmentRepository
                .existsByDoctorDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                        doctor.getDoctorId(),
                        date,
                        time,
                        AppointmentStatus.CANCELLED);

        if (existsActive) {
            throw new IllegalStateException("Slot already booked and is currently active");
        }

        // 2. ✅ THE CRITICAL UPDATE: Look for an existing CANCELLED record to REUSE
        // This prevents the "Duplicate entry" error by performing an UPDATE instead of an INSERT.
        Optional<Appointment> existingCancelled = appointmentRepository
                .findByDoctorAndAppointmentDateAndAppointmentTimeAndStatus(
                        doctor, date, time, AppointmentStatus.CANCELLED);

        Appointment appointment;
        if (existingCancelled.isPresent()) {
            // We found the cancelled row from your screenshot! We will REUSE its ID.
            appointment = existingCancelled.get();
        } else {
            // No row exists at all for this time, so we create a new one.
            appointment = new Appointment();
            appointment.setDoctor(doctor);
            appointment.setAppointmentDate(date);
            appointment.setAppointmentTime(time);
            appointment.setStartTime(time);
            appointment.setEndTime(time.plusMinutes(30));
        }

        // 3. Update the fields with the NEW patient's information
        appointment.setPatient(patient);
        appointment.setReason(dto.getReason());
        appointment.setStatus(AppointmentStatus.APPROVED);

        // 4. Save: Hibernate performs an UPDATE if the row existed, satisfying the DB constraint.
        Appointment saved = appointmentRepository.save(appointment);

        ResponseStructure<Appointment> r = new ResponseStructure<>();
        r.setStatuscode(HttpStatus.OK.value());
        r.setMessage("Appointment booked successfully");
        r.setData(saved);

        return new ResponseEntity<>(r, HttpStatus.OK);
    }



    private List<AvailableSlotDto> generateSlots(LocalTime startTime, LocalTime endTime) {

        List<AvailableSlotDto> slots = new ArrayList<>();

        int duration = 30; // since your output shows 30-minute gaps

        LocalTime current = startTime;

        while (!current.isAfter(endTime.minusMinutes(duration))) {

            LocalTime slotStart = current;
            LocalTime slotEnd = current.plusMinutes(duration);

            AvailableSlotDto dto = new AvailableSlotDto();

            // Save string values
            dto.setStartTime(slotStart.toString());      // "16:00:00"
            dto.setEndTime(slotEnd.toString());          // "16:30:00"

            dto.setSlot(slotStart.toString());           // "16:00"
            dto.setSlotTime(slotStart.toString());       // "16:00:00"

            String displayTime = slotStart.format(DateTimeFormatter.ofPattern("hh:mm a")).toLowerCase();
            dto.setDisplay(displayTime);                 // "04:00 pm"

            slots.add(dto);

            current = slotEnd;
        }

        return slots;
    }

}
