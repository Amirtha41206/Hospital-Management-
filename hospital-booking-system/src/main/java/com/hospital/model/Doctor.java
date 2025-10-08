package com.hospital.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Doctor {
    private int id;
    private int userId;
    private User user; // User details
    private int specializationId;
    private Specialization specialization;
    private String licenseNumber;
    private int experienceYears;
    private String qualification;
    private BigDecimal consultationFee;
    private String bio;
    private String profileImage;
    private boolean isAvailable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public Doctor() {}

    // Constructor
    public Doctor(int userId, int specializationId, String licenseNumber, 
                  int experienceYears, String qualification, BigDecimal consultationFee) {
        this.userId = userId;
        this.specializationId = specializationId;
        this.licenseNumber = licenseNumber;
        this.experienceYears = experienceYears;
        this.qualification = qualification;
        this.consultationFee = consultationFee;
        this.isAvailable = true;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public int getSpecializationId() { return specializationId; }
    public void setSpecializationId(int specializationId) { this.specializationId = specializationId; }

    public Specialization getSpecialization() { return specialization; }
    public void setSpecialization(Specialization specialization) { this.specialization = specialization; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }

    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Helper methods
    public String getDoctorName() {
        return user != null ? user.getFullName() : "";
    }

    public String getSpecializationName() {
        return specialization != null ? specialization.getName() : "";
    }

    @Override
    public String toString() {
        return "Doctor{" +
                "id=" + id +
                ", userId=" + userId +
                ", specializationId=" + specializationId +
                ", licenseNumber='" + licenseNumber + '\'' +
                ", experienceYears=" + experienceYears +
                ", qualification='" + qualification + '\'' +
                ", consultationFee=" + consultationFee +
                ", isAvailable=" + isAvailable +
                '}';
    }
}