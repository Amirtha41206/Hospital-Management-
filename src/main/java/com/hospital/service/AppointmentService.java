package com.hospital.service;

import com.hospital.model.*;
import com.hospital.repository.AppointmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public List<Appointment> getAppointmentsForDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    public List<Appointment> getAppointmentsForPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    @Transactional
    public Appointment bookAppointment(Doctor doctor, Patient patient, LocalDateTime requestedTime, String notes) {
        LocalDateTime startOfHour = requestedTime.withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfHour = startOfHour.plusHours(1);
        boolean conflict = !appointmentRepository
                .findByDoctorIdAndAppointmentTimeBetween(doctor.getId(), startOfHour, endOfHour)
                .isEmpty();
        if (conflict) {
            throw new IllegalArgumentException("Selected time is not available");
        }
        Appointment appt = new Appointment();
        appt.setDoctor(doctor);
        appt.setPatient(patient);
        appt.setAppointmentTime(requestedTime);
        appt.setStatus(AppointmentStatus.PENDING);
        appt.setNotes(notes);
        return appointmentRepository.save(appt);
    }
}

