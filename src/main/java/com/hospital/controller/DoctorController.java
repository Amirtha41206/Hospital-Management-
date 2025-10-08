package com.hospital.controller;

import com.hospital.model.*;
import com.hospital.repository.DoctorRepository;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {
    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public DoctorController(DoctorRepository doctorRepository, DoctorService doctorService, AppointmentService appointmentService) {
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/appointments")
    public List<Appointment> myAppointments(Authentication authentication) {
        Doctor doctor = doctorRepository.findAll().stream()
                .filter(d -> d.getUser().getUsername().equals(authentication.getName()))
                .findFirst().orElseThrow();
        return appointmentService.getAppointmentsForDoctor(doctor.getId());
    }

    @PostMapping("/appointments/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        AppointmentStatus status = AppointmentStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(doctorService.updateAppointmentStatus(id, status));
    }

    @PostMapping("/availability")
    public ResponseEntity<?> setAvailability(@RequestBody Map<String, String> body, Authentication authentication) {
        Doctor doctor = doctorRepository.findAll().stream()
                .filter(d -> d.getUser().getUsername().equals(authentication.getName()))
                .findFirst().orElseThrow();
        DayOfWeek day = DayOfWeek.valueOf(body.get("dayOfWeek"));
        LocalTime start = LocalTime.parse(body.get("startTime"));
        LocalTime end = LocalTime.parse(body.get("endTime"));
        return ResponseEntity.ok(doctorService.setAvailability(doctor, day, start, end));
    }

    @GetMapping("/availability")
    public List<Availability> getAvailability(Authentication authentication) {
        Doctor doctor = doctorRepository.findAll().stream()
                .filter(d -> d.getUser().getUsername().equals(authentication.getName()))
                .findFirst().orElseThrow();
        return doctorService.getAvailability(doctor.getId());
    }
}

