package com.example.demo.serviceimpl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.SlotDTO;
import com.example.demo.ennums.AppointmentStatus;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.DoctorAvailability;
import com.example.demo.exception.DoctorNotFoundException;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorAvailabilityRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.service.DoctorAvailabilityService;

@Service
public class DoctorAvailabilityServiceImpl implements DoctorAvailabilityService {

    private static final int SLOT_MINUTES = 30;
    private static final String DOCTOR_NOT_FOUND_MSG = "Doctor not found";
    private static final String AVAILABILITY_NOT_FOUND_MSG = "Availability not found";

    private final DoctorRepository doctorRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    private final AppointmentRepository appointmentRepository;

    public DoctorAvailabilityServiceImpl(
            DoctorRepository doctorRepository,
            DoctorAvailabilityRepository availabilityRepository,
            AppointmentRepository appointmentRepository) {

        this.doctorRepository = doctorRepository;
        this.availabilityRepository = availabilityRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // ================= ADD AVAILABILITY =================

    @Override
    public DoctorAvailability addAvailability(int doctorId, DoctorAvailability availability) {

        Doctor doctor = getDoctorOrThrow(doctorId);
        availability.setDoctor(doctor);

        return availabilityRepository.save(availability);
    }

    // ================= GET AVAILABILITY =================

    @Override
    public List<DoctorAvailability> getAvailabilityByDoctor(int doctorId) {

        Doctor doctor = getDoctorOrThrow(doctorId);
        return availabilityRepository.findByDoctor(doctor);
    }

    // ================= UPDATE AVAILABILITY =================

    @Override
    public DoctorAvailability updateAvailability(
            int availabilityId,
            DoctorAvailability updatedAvailability) {

        DoctorAvailability existing = availabilityRepository.findById(availabilityId)
                .orElseThrow(() ->
                        new IllegalArgumentException(AVAILABILITY_NOT_FOUND_MSG));

        existing.setDayOfWeek(updatedAvailability.getDayOfWeek());
        existing.setStartTime(updatedAvailability.getStartTime());
        existing.setEndTime(updatedAvailability.getEndTime());

        return availabilityRepository.save(existing);
    }

    // ================= DELETE AVAILABILITY =================

    @Override
    public void deleteAvailability(int availabilityId) {

        if (!availabilityRepository.existsById(availabilityId)) {
            throw new IllegalArgumentException(AVAILABILITY_NOT_FOUND_MSG);
        }

        availabilityRepository.deleteById(availabilityId);
    }

    // ================= GET AVAILABLE SLOTS =================

    @Override
    public List<SlotDTO> getAvailableSlots(int doctorId, LocalDate date) {

        Doctor doctor = getDoctorOrThrow(doctorId);

        List<DoctorAvailability> availabilities =
                availabilityRepository.findByDoctorAndDayOfWeek(
                        doctor, date.getDayOfWeek());

        List<Appointment> appointments =
                getActiveAppointments(doctorId, date);

        return generateFreeSlots(availabilities, appointments, date);
    }

    // ================= HELPER METHODS =================

    private Doctor getDoctorOrThrow(int doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new DoctorNotFoundException(DOCTOR_NOT_FOUND_MSG));
    }

    private List<Appointment> getActiveAppointments(int doctorId, LocalDate date) {
        // ✅ This matches the method signature we defined in AppointmentRepository
        // It will return everything EXCEPT cancelled appointments, effectively
        // freeing up those time slots for the frontend.
        return appointmentRepository
                .findByDoctorDoctorIdAndAppointmentDateAndStatusNot(
                        doctorId,
                        date,
                        AppointmentStatus.CANCELLED
                );
    }

    private List<SlotDTO> generateFreeSlots(
            List<DoctorAvailability> availabilities,
            List<Appointment> appointments,
            LocalDate date) {

        List<SlotDTO> freeSlots = new ArrayList<>();

        for (DoctorAvailability availability : availabilities) {
            LocalTime slotStart = availability.getStartTime();
            LocalTime slotEndLimit = availability.getEndTime();

            while (isValidSlot(slotStart, slotEndLimit, date)) {

                LocalTime slotEnd = slotStart.plusMinutes(SLOT_MINUTES);

                if (!hasOverlap(slotStart, slotEnd, appointments)) {
                    freeSlots.add(new SlotDTO(slotStart, slotEnd));
                }

                slotStart = slotEnd;
            }
        }
        return freeSlots;
    }

    private boolean isValidSlot(
            LocalTime start,
            LocalTime availabilityEnd,
            LocalDate date) {

        LocalTime slotEnd = start.plusMinutes(SLOT_MINUTES);

        if (slotEnd.isAfter(availabilityEnd)) {
            return false;
        }

        return !(date.equals(LocalDate.now())
                && slotEnd.isBefore(LocalTime.now()));
    }

    private boolean hasOverlap(
            LocalTime slotStart,
            LocalTime slotEnd,
            List<Appointment> appointments) {

        for (Appointment appointment : appointments) {

            LocalTime apptStart = getAppointmentStart(appointment);
            LocalTime apptEnd = getAppointmentEnd(appointment, apptStart);

            if (apptStart.isBefore(slotEnd) && apptEnd.isAfter(slotStart)) {
                return true;
            }
        }
        return false;
    }

    private LocalTime getAppointmentStart(Appointment appointment) {
        return appointment.getStartTime() != null
                ? appointment.getStartTime()
                : appointment.getAppointmentTime();
    }

    private LocalTime getAppointmentEnd(
            Appointment appointment,
            LocalTime start) {

        return appointment.getEndTime() != null
                ? appointment.getEndTime()
                : start.plusMinutes(SLOT_MINUTES);
    }
}
