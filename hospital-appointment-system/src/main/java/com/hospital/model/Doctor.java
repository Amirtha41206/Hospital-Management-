package com.hospital.model;

import java.sql.Time;

public class Doctor {
    private int doctorId;
    private int userId;
    private String fullName;
    private String specialization;
    private String qualification;
    private String phone;
    private Time availabilityStart;
    private Time availabilityEnd;
    private String status; // ACTIVE, INACTIVE
    private String email; // For joined queries

    // Constructors
    public Doctor() {}

    public Doctor(int doctorId, int userId, String fullName, String specialization) {
        this.doctorId = doctorId;
        this.userId = userId;
        this.fullName = fullName;
        this.specialization = specialization;
    }

    // Getters and Setters
    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Time getAvailabilityStart() {
        return availabilityStart;
    }

    public void setAvailabilityStart(Time availabilityStart) {
        this.availabilityStart = availabilityStart;
    }

    public Time getAvailabilityEnd() {
        return availabilityEnd;
    }

    public void setAvailabilityEnd(Time availabilityEnd) {
        this.availabilityEnd = availabilityEnd;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
