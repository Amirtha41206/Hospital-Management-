package com.hospital.controller;

import com.hospital.model.Doctor;
import com.hospital.repository.DoctorRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final DoctorRepository doctorRepository;

    public PublicController(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @GetMapping("/doctors")
    public List<Doctor> search(@RequestParam(name = "spec", defaultValue = "") String spec) {
        if (spec.isBlank()) return doctorRepository.findAll();
        return doctorRepository.findBySpecializationContainingIgnoreCase(spec);
    }
}

