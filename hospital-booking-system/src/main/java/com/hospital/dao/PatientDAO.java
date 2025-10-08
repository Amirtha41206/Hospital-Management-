package com.hospital.dao;

import com.hospital.model.Patient;
import com.hospital.model.User;
import com.hospital.util.DatabaseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {
    private static final Logger logger = LoggerFactory.getLogger(PatientDAO.class);

    // SQL Queries
    private static final String INSERT_PATIENT = 
        "INSERT INTO patients (user_id, date_of_birth, gender, address, emergency_contact_name, emergency_contact_phone, blood_group, allergies, medical_history) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_PATIENT_BY_ID = 
        "SELECT p.*, u.* FROM patients p " +
        "JOIN users u ON p.user_id = u.id " +
        "WHERE p.id = ?";
    
    private static final String SELECT_PATIENT_BY_USER_ID = 
        "SELECT p.*, u.* FROM patients p " +
        "JOIN users u ON p.user_id = u.id " +
        "WHERE p.user_id = ?";
    
    private static final String SELECT_ALL_PATIENTS = 
        "SELECT p.*, u.* FROM patients p " +
        "JOIN users u ON p.user_id = u.id " +
        "WHERE u.is_active = TRUE " +
        "ORDER BY u.first_name, u.last_name";
    
    private static final String UPDATE_PATIENT = 
        "UPDATE patients SET date_of_birth = ?, gender = ?, address = ?, emergency_contact_name = ?, emergency_contact_phone = ?, blood_group = ?, allergies = ?, medical_history = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    
    private static final String DELETE_PATIENT = 
        "DELETE FROM patients WHERE id = ?";
    
    private static final String SEARCH_PATIENTS = 
        "SELECT p.*, u.* FROM patients p " +
        "JOIN users u ON p.user_id = u.id " +
        "WHERE u.is_active = TRUE AND " +
        "(u.first_name LIKE ? OR u.last_name LIKE ? OR u.email LIKE ? OR u.phone LIKE ?) " +
        "ORDER BY u.first_name, u.last_name";

    /**
     * Create a new patient
     */
    public boolean createPatient(Patient patient) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_PATIENT, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setInt(1, patient.getUserId());
            statement.setDate(2, patient.getDateOfBirth() != null ? Date.valueOf(patient.getDateOfBirth()) : null);
            statement.setString(3, patient.getGender() != null ? patient.getGender().name() : null);
            statement.setString(4, patient.getAddress());
            statement.setString(5, patient.getEmergencyContactName());
            statement.setString(6, patient.getEmergencyContactPhone());
            statement.setString(7, patient.getBloodGroup());
            statement.setString(8, patient.getAllergies());
            statement.setString(9, patient.getMedicalHistory());

            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        patient.setId(generatedKeys.getInt(1));
                    }
                }
                logger.info("Patient created successfully for user ID: {}", patient.getUserId());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating patient for user ID: {}", patient.getUserId(), e);
        }
        return false;
    }

    /**
     * Get patient by ID
     */
    public Patient getPatientById(int id) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_PATIENT_BY_ID)) {
            
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToPatient(resultSet);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting patient by ID: {}", id, e);
        }
        return null;
    }

    /**
     * Get patient by user ID
     */
    public Patient getPatientByUserId(int userId) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_PATIENT_BY_USER_ID)) {
            
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToPatient(resultSet);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting patient by user ID: {}", userId, e);
        }
        return null;
    }

    /**
     * Get all patients
     */
    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_PATIENTS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                patients.add(mapResultSetToPatient(resultSet));
            }
        } catch (SQLException e) {
            logger.error("Error getting all patients", e);
        }
        return patients;
    }

    /**
     * Search patients by name, email, or phone
     */
    public List<Patient> searchPatients(String searchTerm) {
        List<Patient> patients = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SEARCH_PATIENTS)) {
            
            String searchPattern = "%" + searchTerm + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);
            statement.setString(4, searchPattern);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    patients.add(mapResultSetToPatient(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.error("Error searching patients with term: {}", searchTerm, e);
        }
        return patients;
    }

    /**
     * Update patient information
     */
    public boolean updatePatient(Patient patient) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_PATIENT)) {
            
            statement.setDate(1, patient.getDateOfBirth() != null ? Date.valueOf(patient.getDateOfBirth()) : null);
            statement.setString(2, patient.getGender() != null ? patient.getGender().name() : null);
            statement.setString(3, patient.getAddress());
            statement.setString(4, patient.getEmergencyContactName());
            statement.setString(5, patient.getEmergencyContactPhone());
            statement.setString(6, patient.getBloodGroup());
            statement.setString(7, patient.getAllergies());
            statement.setString(8, patient.getMedicalHistory());
            statement.setInt(9, patient.getId());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Patient updated successfully: {}", patient.getId());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating patient: {}", patient.getId(), e);
        }
        return false;
    }

    /**
     * Delete patient
     */
    public boolean deletePatient(int patientId) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_PATIENT)) {
            
            statement.setInt(1, patientId);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Patient deleted successfully: {}", patientId);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error deleting patient: {}", patientId, e);
        }
        return false;
    }

    /**
     * Map ResultSet to Patient object
     */
    private Patient mapResultSetToPatient(ResultSet resultSet) throws SQLException {
        Patient patient = new Patient();
        patient.setId(resultSet.getInt("id"));
        patient.setUserId(resultSet.getInt("user_id"));
        
        Date dateOfBirth = resultSet.getDate("date_of_birth");
        if (dateOfBirth != null) {
            patient.setDateOfBirth(dateOfBirth.toLocalDate());
        }
        
        String genderStr = resultSet.getString("gender");
        if (genderStr != null) {
            patient.setGender(Patient.Gender.valueOf(genderStr));
        }
        
        patient.setAddress(resultSet.getString("address"));
        patient.setEmergencyContactName(resultSet.getString("emergency_contact_name"));
        patient.setEmergencyContactPhone(resultSet.getString("emergency_contact_phone"));
        patient.setBloodGroup(resultSet.getString("blood_group"));
        patient.setAllergies(resultSet.getString("allergies"));
        patient.setMedicalHistory(resultSet.getString("medical_history"));
        
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            patient.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            patient.setUpdatedAt(updatedAt.toLocalDateTime());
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
        
        Timestamp userCreatedAt = resultSet.getTimestamp("created_at");
        if (userCreatedAt != null) {
            user.setCreatedAt(userCreatedAt.toLocalDateTime());
        }
        
        Timestamp userUpdatedAt = resultSet.getTimestamp("updated_at");
        if (userUpdatedAt != null) {
            user.setUpdatedAt(userUpdatedAt.toLocalDateTime());
        }
        
        patient.setUser(user);

        return patient;
    }
}