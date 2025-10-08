package com.hospital.dao;

import com.hospital.model.Doctor;
import com.hospital.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    public int createDoctor(int userId, String fullName, String specialization, String qualification, 
                           String phone, Time availabilityStart, Time availabilityEnd) {
        String query = "INSERT INTO doctors (user_id, full_name, specialization, qualification, phone, availability_start, availability_end) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, userId);
            stmt.setString(2, fullName);
            stmt.setString(3, specialization);
            stmt.setString(4, qualification);
            stmt.setString(5, phone);
            stmt.setTime(6, availabilityStart);
            stmt.setTime(7, availabilityEnd);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public Doctor getDoctorByUserId(int userId) {
        String query = "SELECT d.*, u.email FROM doctors d JOIN users u ON d.user_id = u.user_id WHERE d.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDoctor(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Doctor getDoctorById(int doctorId) {
        String query = "SELECT d.*, u.email FROM doctors d JOIN users u ON d.user_id = u.user_id WHERE d.doctor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDoctor(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        String query = "SELECT d.*, u.email FROM doctors d JOIN users u ON d.user_id = u.user_id WHERE d.status = 'ACTIVE' ORDER BY d.full_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                doctors.add(mapResultSetToDoctor(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return doctors;
    }

    public List<Doctor> searchDoctorsBySpecialization(String specialization) {
        List<Doctor> doctors = new ArrayList<>();
        String query = "SELECT d.*, u.email FROM doctors d JOIN users u ON d.user_id = u.user_id WHERE d.specialization LIKE ? AND d.status = 'ACTIVE' ORDER BY d.full_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, "%" + specialization + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                doctors.add(mapResultSetToDoctor(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return doctors;
    }

    public List<String> getAllSpecializations() {
        List<String> specializations = new ArrayList<>();
        String query = "SELECT DISTINCT specialization FROM doctors WHERE status = 'ACTIVE' ORDER BY specialization";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                specializations.add(rs.getString("specialization"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return specializations;
    }

    public boolean updateDoctor(int doctorId, String fullName, String specialization, String qualification, String phone) {
        String query = "UPDATE doctors SET full_name = ?, specialization = ?, qualification = ?, phone = ? WHERE doctor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, fullName);
            stmt.setString(2, specialization);
            stmt.setString(3, qualification);
            stmt.setString(4, phone);
            stmt.setInt(5, doctorId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateAvailability(int doctorId, Time startTime, Time endTime) {
        String query = "UPDATE doctors SET availability_start = ?, availability_end = ? WHERE doctor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setTime(1, startTime);
            stmt.setTime(2, endTime);
            stmt.setInt(3, doctorId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStatus(int doctorId, String status) {
        String query = "UPDATE doctors SET status = ? WHERE doctor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, doctorId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteDoctor(int doctorId) {
        String query = "DELETE FROM doctors WHERE doctor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, doctorId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Doctor mapResultSetToDoctor(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setDoctorId(rs.getInt("doctor_id"));
        doctor.setUserId(rs.getInt("user_id"));
        doctor.setFullName(rs.getString("full_name"));
        doctor.setSpecialization(rs.getString("specialization"));
        doctor.setQualification(rs.getString("qualification"));
        doctor.setPhone(rs.getString("phone"));
        doctor.setAvailabilityStart(rs.getTime("availability_start"));
        doctor.setAvailabilityEnd(rs.getTime("availability_end"));
        doctor.setStatus(rs.getString("status"));
        doctor.setEmail(rs.getString("email"));
        return doctor;
    }
}
