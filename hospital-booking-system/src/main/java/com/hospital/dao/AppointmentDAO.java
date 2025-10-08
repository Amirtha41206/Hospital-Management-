package com.hospital.dao;

import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.model.Specialization;
import com.hospital.model.User;
import com.hospital.util.DatabaseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {
    private static final Logger logger = LoggerFactory.getLogger(AppointmentDAO.class);

    // SQL Queries
    private static final String INSERT_APPOINTMENT = 
        "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, reason_for_visit) VALUES (?, ?, ?, ?, ?)";
    
    private static final String SELECT_APPOINTMENT_BY_ID = 
        "SELECT a.*, " +
        "p.*, pu.first_name as patient_first_name, pu.last_name as patient_last_name, pu.email as patient_email, pu.phone as patient_phone, " +
        "d.*, du.first_name as doctor_first_name, du.last_name as doctor_last_name, du.email as doctor_email, du.phone as doctor_phone, " +
        "s.name as specialization_name, s.description as specialization_description " +
        "FROM appointments a " +
        "JOIN patients p ON a.patient_id = p.id " +
        "JOIN users pu ON p.user_id = pu.id " +
        "JOIN doctors d ON a.doctor_id = d.id " +
        "JOIN users du ON d.user_id = du.id " +
        "JOIN specializations s ON d.specialization_id = s.id " +
        "WHERE a.id = ?";
    
    private static final String SELECT_APPOINTMENTS_BY_PATIENT = 
        "SELECT a.*, " +
        "p.*, pu.first_name as patient_first_name, pu.last_name as patient_last_name, pu.email as patient_email, pu.phone as patient_phone, " +
        "d.*, du.first_name as doctor_first_name, du.last_name as doctor_last_name, du.email as doctor_email, du.phone as doctor_phone, " +
        "s.name as specialization_name, s.description as specialization_description " +
        "FROM appointments a " +
        "JOIN patients p ON a.patient_id = p.id " +
        "JOIN users pu ON p.user_id = pu.id " +
        "JOIN doctors d ON a.doctor_id = d.id " +
        "JOIN users du ON d.user_id = du.id " +
        "JOIN specializations s ON d.specialization_id = s.id " +
        "WHERE a.patient_id = ? " +
        "ORDER BY a.appointment_date DESC, a.appointment_time DESC";
    
    private static final String SELECT_APPOINTMENTS_BY_DOCTOR = 
        "SELECT a.*, " +
        "p.*, pu.first_name as patient_first_name, pu.last_name as patient_last_name, pu.email as patient_email, pu.phone as patient_phone, " +
        "d.*, du.first_name as doctor_first_name, du.last_name as doctor_last_name, du.email as doctor_email, du.phone as doctor_phone, " +
        "s.name as specialization_name, s.description as specialization_description " +
        "FROM appointments a " +
        "JOIN patients p ON a.patient_id = p.id " +
        "JOIN users pu ON p.user_id = pu.id " +
        "JOIN doctors d ON a.doctor_id = d.id " +
        "JOIN users du ON d.user_id = du.id " +
        "JOIN specializations s ON d.specialization_id = s.id " +
        "WHERE a.doctor_id = ? " +
        "ORDER BY a.appointment_date ASC, a.appointment_time ASC";
    
    private static final String SELECT_ALL_APPOINTMENTS = 
        "SELECT a.*, " +
        "p.*, pu.first_name as patient_first_name, pu.last_name as patient_last_name, pu.email as patient_email, pu.phone as patient_phone, " +
        "d.*, du.first_name as doctor_first_name, du.last_name as doctor_last_name, du.email as doctor_email, du.phone as doctor_phone, " +
        "s.name as specialization_name, s.description as specialization_description " +
        "FROM appointments a " +
        "JOIN patients p ON a.patient_id = p.id " +
        "JOIN users pu ON p.user_id = pu.id " +
        "JOIN doctors d ON a.doctor_id = d.id " +
        "JOIN users du ON d.user_id = du.id " +
        "JOIN specializations s ON d.specialization_id = s.id " +
        "ORDER BY a.created_at DESC";
    
    private static final String SELECT_APPOINTMENTS_BY_STATUS = 
        "SELECT a.*, " +
        "p.*, pu.first_name as patient_first_name, pu.last_name as patient_last_name, pu.email as patient_email, pu.phone as patient_phone, " +
        "d.*, du.first_name as doctor_first_name, du.last_name as doctor_last_name, du.email as doctor_email, du.phone as doctor_phone, " +
        "s.name as specialization_name, s.description as specialization_description " +
        "FROM appointments a " +
        "JOIN patients p ON a.patient_id = p.id " +
        "JOIN users pu ON p.user_id = pu.id " +
        "JOIN doctors d ON a.doctor_id = d.id " +
        "JOIN users du ON d.user_id = du.id " +
        "JOIN specializations s ON d.specialization_id = s.id " +
        "WHERE a.status = ? " +
        "ORDER BY a.appointment_date ASC, a.appointment_time ASC";
    
    private static final String UPDATE_APPOINTMENT_STATUS = 
        "UPDATE appointments SET status = ?, doctor_notes = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    
    private static final String UPDATE_APPOINTMENT = 
        "UPDATE appointments SET appointment_date = ?, appointment_time = ?, reason_for_visit = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    
    private static final String UPDATE_APPOINTMENT_PRESCRIPTION = 
        "UPDATE appointments SET prescription = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    
    private static final String CHECK_DOCTOR_AVAILABILITY = 
        "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_date = ? AND appointment_time = ? AND status IN ('PENDING', 'APPROVED')";
    
    private static final String DELETE_APPOINTMENT = 
        "DELETE FROM appointments WHERE id = ?";

    /**
     * Create a new appointment
     */
    public boolean createAppointment(Appointment appointment) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_APPOINTMENT, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setInt(1, appointment.getPatientId());
            statement.setInt(2, appointment.getDoctorId());
            statement.setDate(3, Date.valueOf(appointment.getAppointmentDate()));
            statement.setTime(4, Time.valueOf(appointment.getAppointmentTime()));
            statement.setString(5, appointment.getReasonForVisit());

            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        appointment.setId(generatedKeys.getInt(1));
                    }
                }
                logger.info("Appointment created successfully: Patient {} with Doctor {}", 
                           appointment.getPatientId(), appointment.getDoctorId());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating appointment: Patient {} with Doctor {}", 
                        appointment.getPatientId(), appointment.getDoctorId(), e);
        }
        return false;
    }

    /**
     * Get appointment by ID
     */
    public Appointment getAppointmentById(int id) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_APPOINTMENT_BY_ID)) {
            
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToAppointment(resultSet);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting appointment by ID: {}", id, e);
        }
        return null;
    }

    /**
     * Get appointments by patient ID
     */
    public List<Appointment> getAppointmentsByPatient(int patientId) {
        List<Appointment> appointments = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_APPOINTMENTS_BY_PATIENT)) {
            
            statement.setInt(1, patientId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    appointments.add(mapResultSetToAppointment(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting appointments by patient: {}", patientId, e);
        }
        return appointments;
    }

    /**
     * Get appointments by doctor ID
     */
    public List<Appointment> getAppointmentsByDoctor(int doctorId) {
        List<Appointment> appointments = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_APPOINTMENTS_BY_DOCTOR)) {
            
            statement.setInt(1, doctorId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    appointments.add(mapResultSetToAppointment(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting appointments by doctor: {}", doctorId, e);
        }
        return appointments;
    }

    /**
     * Get all appointments
     */
    public List<Appointment> getAllAppointments() {
        List<Appointment> appointments = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_APPOINTMENTS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                appointments.add(mapResultSetToAppointment(resultSet));
            }
        } catch (SQLException e) {
            logger.error("Error getting all appointments", e);
        }
        return appointments;
    }

    /**
     * Get appointments by status
     */
    public List<Appointment> getAppointmentsByStatus(Appointment.AppointmentStatus status) {
        List<Appointment> appointments = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_APPOINTMENTS_BY_STATUS)) {
            
            statement.setString(1, status.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    appointments.add(mapResultSetToAppointment(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting appointments by status: {}", status, e);
        }
        return appointments;
    }

    /**
     * Update appointment status
     */
    public boolean updateAppointmentStatus(int appointmentId, Appointment.AppointmentStatus status, String doctorNotes) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_APPOINTMENT_STATUS)) {
            
            statement.setString(1, status.name());
            statement.setString(2, doctorNotes);
            statement.setInt(3, appointmentId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Appointment status updated: {} - {}", appointmentId, status);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating appointment status: {}", appointmentId, e);
        }
        return false;
    }

    /**
     * Update appointment details
     */
    public boolean updateAppointment(Appointment appointment) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_APPOINTMENT)) {
            
            statement.setDate(1, Date.valueOf(appointment.getAppointmentDate()));
            statement.setTime(2, Time.valueOf(appointment.getAppointmentTime()));
            statement.setString(3, appointment.getReasonForVisit());
            statement.setInt(4, appointment.getId());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Appointment updated successfully: {}", appointment.getId());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating appointment: {}", appointment.getId(), e);
        }
        return false;
    }

    /**
     * Update appointment prescription
     */
    public boolean updateAppointmentPrescription(int appointmentId, String prescription) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_APPOINTMENT_PRESCRIPTION)) {
            
            statement.setString(1, prescription);
            statement.setInt(2, appointmentId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Appointment prescription updated: {}", appointmentId);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating appointment prescription: {}", appointmentId, e);
        }
        return false;
    }

    /**
     * Check if doctor is available at specific date and time
     */
    public boolean isDoctorAvailable(int doctorId, LocalDate date, LocalTime time) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(CHECK_DOCTOR_AVAILABILITY)) {
            
            statement.setInt(1, doctorId);
            statement.setDate(2, Date.valueOf(date));
            statement.setTime(3, Time.valueOf(time));
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) == 0;
                }
            }
        } catch (SQLException e) {
            logger.error("Error checking doctor availability: Doctor {} on {} at {}", doctorId, date, time, e);
        }
        return false;
    }

    /**
     * Delete appointment
     */
    public boolean deleteAppointment(int appointmentId) {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_APPOINTMENT)) {
            
            statement.setInt(1, appointmentId);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Appointment deleted successfully: {}", appointmentId);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error deleting appointment: {}", appointmentId, e);
        }
        return false;
    }

    /**
     * Map ResultSet to Appointment object
     */
    private Appointment mapResultSetToAppointment(ResultSet resultSet) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setId(resultSet.getInt("id"));
        appointment.setPatientId(resultSet.getInt("patient_id"));
        appointment.setDoctorId(resultSet.getInt("doctor_id"));
        
        Date appointmentDate = resultSet.getDate("appointment_date");
        if (appointmentDate != null) {
            appointment.setAppointmentDate(appointmentDate.toLocalDate());
        }
        
        Time appointmentTime = resultSet.getTime("appointment_time");
        if (appointmentTime != null) {
            appointment.setAppointmentTime(appointmentTime.toLocalTime());
        }
        
        String statusStr = resultSet.getString("status");
        if (statusStr != null) {
            appointment.setStatus(Appointment.AppointmentStatus.valueOf(statusStr));
        }
        
        appointment.setReasonForVisit(resultSet.getString("reason_for_visit"));
        appointment.setDoctorNotes(resultSet.getString("doctor_notes"));
        appointment.setPrescription(resultSet.getString("prescription"));
        
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            appointment.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            appointment.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        // Map Patient information
        Patient patient = new Patient();
        patient.setId(resultSet.getInt("patient_id"));
        
        User patientUser = new User();
        patientUser.setFirstName(resultSet.getString("patient_first_name"));
        patientUser.setLastName(resultSet.getString("patient_last_name"));
        patientUser.setEmail(resultSet.getString("patient_email"));
        patientUser.setPhone(resultSet.getString("patient_phone"));
        patient.setUser(patientUser);
        appointment.setPatient(patient);

        // Map Doctor information
        Doctor doctor = new Doctor();
        doctor.setId(resultSet.getInt("doctor_id"));
        
        User doctorUser = new User();
        doctorUser.setFirstName(resultSet.getString("doctor_first_name"));
        doctorUser.setLastName(resultSet.getString("doctor_last_name"));
        doctorUser.setEmail(resultSet.getString("doctor_email"));
        doctorUser.setPhone(resultSet.getString("doctor_phone"));
        doctor.setUser(doctorUser);
        
        Specialization specialization = new Specialization();
        specialization.setName(resultSet.getString("specialization_name"));
        specialization.setDescription(resultSet.getString("specialization_description"));
        doctor.setSpecialization(specialization);
        
        appointment.setDoctor(doctor);

        return appointment;
    }
}