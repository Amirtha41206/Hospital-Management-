package com.hospital.dao;

import com.hospital.model.Doctor;
import com.hospital.model.Specialization;
import com.hospital.model.User;
import com.hospital.util.DatabaseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {
    private static final Logger logger = LoggerFactory.getLogger(DoctorDAO.class);

    // SQL Queries
    private static final String INSERT_DOCTOR = 
        "INSERT INTO doctors (user_id, specialization_id, license_number, experience_years, qualification, consultation_fee, bio) VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_DOCTOR_BY_ID = 
        "SELECT d.*, u.*, s.name as specialization_name, s.description as specialization_description " +
        "FROM doctors d " +
        "JOIN users u ON d.user_id = u.id " +
        "JOIN specializations s ON d.specialization_id = s.id " +
        "WHERE d.id = ?";
    
    private static final String SELECT_DOCTOR_BY_USER_ID = 
        "SELECT d.*, u.*, s.name as specialization_name, s.description as specialization_description " +
        "FROM doctors d " +
        "JOIN users u ON d.user_id = u.id " +
        "JOIN specializations s ON d.specialization_id = s.id " +
        "WHERE d.user_id = ?";
    
    private static final String SELECT_ALL_DOCTORS = 
        "SELECT d.*, u.*, s.name as specialization_name, s.description as specialization_description " +
        "FROM doctors d " +
        "JOIN users u ON d.user_id = u.id " +
        "JOIN specializations s ON d.specialization_id = s.id " +
        "WHERE u.is_active = TRUE " +
        "ORDER BY u.first_name, u.last_name";
    
    private static final String SELECT_DOCTORS_BY_SPECIALIZATION = 
        "SELECT d.*, u.*, s.name as specialization_name, s.description as specialization_description " +
        "FROM doctors d " +
        "JOIN users u ON d.user_id = u.id " +
        "JOIN specializations s ON d.specialization_id = s.id " +
        "WHERE d.specialization_id = ? AND u.is_active = TRUE AND d.is_available = TRUE " +
        "ORDER BY u.first_name, u.last_name";
    
    private static final String SELECT_AVAILABLE_DOCTORS = 
        "SELECT d.*, u.*, s.name as specialization_name, s.description as specialization_description " +
        "FROM doctors d " +
        "JOIN users u ON d.user_id = u.id " +
        "JOIN specializations s ON d.specialization_id = s.id " +
        "WHERE d.is_available = TRUE AND u.is_active = TRUE " +
        "ORDER BY u.first_name, u.last_name";
    
    private static final String UPDATE_DOCTOR = 
        "UPDATE doctors SET specialization_id = ?, license_number = ?, experience_years = ?, qualification = ?, consultation_fee = ?, bio = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    
    private static final String UPDATE_DOCTOR_AVAILABILITY = 
        "UPDATE doctors SET is_available = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    
    private static final String DELETE_DOCTOR = 
        "DELETE FROM doctors WHERE id = ?";

    private static final String SELECT_ALL_SPECIALIZATIONS = 
        "SELECT * FROM specializations ORDER BY name";

    /**
     * Create a new doctor
     */
    public boolean createDoctor(Doctor doctor) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_DOCTOR, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setInt(1, doctor.getUserId());
            statement.setInt(2, doctor.getSpecializationId());
            statement.setString(3, doctor.getLicenseNumber());
            statement.setInt(4, doctor.getExperienceYears());
            statement.setString(5, doctor.getQualification());
            statement.setBigDecimal(6, doctor.getConsultationFee());
            statement.setString(7, doctor.getBio());

            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        doctor.setId(generatedKeys.getInt(1));
                    }
                }
                logger.info("Doctor created successfully for user ID: {}", doctor.getUserId());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating doctor for user ID: {}", doctor.getUserId(), e);
        }
        return false;
    }

    /**
     * Get doctor by ID
     */
    public Doctor getDoctorById(int id) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_DOCTOR_BY_ID)) {
            
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToDoctor(resultSet);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting doctor by ID: {}", id, e);
        }
        return null;
    }

    /**
     * Get doctor by user ID
     */
    public Doctor getDoctorByUserId(int userId) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_DOCTOR_BY_USER_ID)) {
            
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToDoctor(resultSet);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting doctor by user ID: {}", userId, e);
        }
        return null;
    }

    /**
     * Get all doctors
     */
    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_DOCTORS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                doctors.add(mapResultSetToDoctor(resultSet));
            }
        } catch (SQLException e) {
            logger.error("Error getting all doctors", e);
        }
        return doctors;
    }

    /**
     * Get doctors by specialization
     */
    public List<Doctor> getDoctorsBySpecialization(int specializationId) {
        List<Doctor> doctors = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_DOCTORS_BY_SPECIALIZATION)) {
            
            statement.setInt(1, specializationId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    doctors.add(mapResultSetToDoctor(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting doctors by specialization: {}", specializationId, e);
        }
        return doctors;
    }

    /**
     * Get available doctors
     */
    public List<Doctor> getAvailableDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_AVAILABLE_DOCTORS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                doctors.add(mapResultSetToDoctor(resultSet));
            }
        } catch (SQLException e) {
            logger.error("Error getting available doctors", e);
        }
        return doctors;
    }

    /**
     * Update doctor information
     */
    public boolean updateDoctor(Doctor doctor) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_DOCTOR)) {
            
            statement.setInt(1, doctor.getSpecializationId());
            statement.setString(2, doctor.getLicenseNumber());
            statement.setInt(3, doctor.getExperienceYears());
            statement.setString(4, doctor.getQualification());
            statement.setBigDecimal(5, doctor.getConsultationFee());
            statement.setString(6, doctor.getBio());
            statement.setInt(7, doctor.getId());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Doctor updated successfully: {}", doctor.getId());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating doctor: {}", doctor.getId(), e);
        }
        return false;
    }

    /**
     * Update doctor availability
     */
    public boolean updateDoctorAvailability(int doctorId, boolean isAvailable) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_DOCTOR_AVAILABILITY)) {
            
            statement.setBoolean(1, isAvailable);
            statement.setInt(2, doctorId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Doctor availability updated: {} - {}", doctorId, isAvailable);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating doctor availability: {}", doctorId, e);
        }
        return false;
    }

    /**
     * Delete doctor
     */
    public boolean deleteDoctor(int doctorId) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_DOCTOR)) {
            
            statement.setInt(1, doctorId);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Doctor deleted successfully: {}", doctorId);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error deleting doctor: {}", doctorId, e);
        }
        return false;
    }

    /**
     * Get all specializations
     */
    public List<Specialization> getAllSpecializations() {
        List<Specialization> specializations = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SPECIALIZATIONS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                Specialization specialization = new Specialization();
                specialization.setId(resultSet.getInt("id"));
                specialization.setName(resultSet.getString("name"));
                specialization.setDescription(resultSet.getString("description"));
                
                Timestamp createdAt = resultSet.getTimestamp("created_at");
                if (createdAt != null) {
                    specialization.setCreatedAt(createdAt.toLocalDateTime());
                }
                
                specializations.add(specialization);
            }
        } catch (SQLException e) {
            logger.error("Error getting all specializations", e);
        }
        return specializations;
    }

    /**
     * Map ResultSet to Doctor object
     */
    private Doctor mapResultSetToDoctor(ResultSet resultSet) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setId(resultSet.getInt("id"));
        doctor.setUserId(resultSet.getInt("user_id"));
        doctor.setSpecializationId(resultSet.getInt("specialization_id"));
        doctor.setLicenseNumber(resultSet.getString("license_number"));
        doctor.setExperienceYears(resultSet.getInt("experience_years"));
        doctor.setQualification(resultSet.getString("qualification"));
        doctor.setConsultationFee(resultSet.getBigDecimal("consultation_fee"));
        doctor.setBio(resultSet.getString("bio"));
        doctor.setProfileImage(resultSet.getString("profile_image"));
        doctor.setAvailable(resultSet.getBoolean("is_available"));
        
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            doctor.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            doctor.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        // Map User information
        User user = new User();
        user.setId(resultSet.getInt("user_id"));
        user.setUsername(resultSet.getString("username"));
        user.setEmail(resultSet.getString("email"));
        user.setRole(User.UserRole.valueOf(resultSet.getString("role")));
        user.setFirstName(resultSet.getString("first_name"));
        user.setLastName(resultSet.getString("last_name"));
        user.setPhone(resultSet.getString("phone"));
        user.setActive(resultSet.getBoolean("is_active"));
        doctor.setUser(user);

        // Map Specialization information
        Specialization specialization = new Specialization();
        specialization.setId(resultSet.getInt("specialization_id"));
        specialization.setName(resultSet.getString("specialization_name"));
        specialization.setDescription(resultSet.getString("specialization_description"));
        doctor.setSpecialization(specialization);

        return doctor;
    }
}