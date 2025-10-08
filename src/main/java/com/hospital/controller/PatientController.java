package com.hospital.controller;

import com.hospital.model.*;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/patient")
public class PatientController {
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentService appointmentService;

    public PatientController(PatientRepository patientRepository, DoctorRepository doctorRepository, AppointmentService appointmentService) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/appointments")
    public List<Appointment> myAppointments(Authentication authentication) {
        Patient patient = patientRepository.findAll().stream()
                .filter(p -> p.getUser().getUsername().equals(authentication.getName()))
                .findFirst().orElseThrow();
        return appointmentService.getAppointmentsForPatient(patient.getId());
    }

    @PostMapping("/appointments")
    public ResponseEntity<?> book(@RequestBody Map<String, String> body, Authentication authentication) {
        Long doctorId = Long.parseLong(body.get("doctorId"));
        LocalDateTime time = LocalDateTime.parse(body.get("appointmentTime"));
        String notes = body.getOrDefault("notes", "");

        Doctor doctor = doctorRepository.findById(doctorId).orElseThrow();
        Patient patient = patientRepository.findAll().stream()
                .filter(p -> p.getUser().getUsername().equals(authentication.getName()))
                .findFirst().orElseThrow();

        Appointment appt = appointmentService.bookAppointment(doctor, patient, time, notes);
        return ResponseEntity.ok(appt);
    }
}

