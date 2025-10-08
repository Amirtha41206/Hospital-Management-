package com.hospital.controller;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.dao.UserDAO;
import com.hospital.model.*;
import com.hospital.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AdminController", urlPatterns = {"/admin/*"})
public class AdminController extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);
    private AuthenticationService authService;
    private UserDAO userDAO;
    private DoctorDAO doctorDAO;
    private PatientDAO patientDAO;
    private AppointmentDAO appointmentDAO;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        authService = new AuthenticationService();
        userDAO = new UserDAO();
        doctorDAO = new DoctorDAO();
        patientDAO = new PatientDAO();
        appointmentDAO = new AppointmentDAO();
        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in and is an admin
        if (!authService.isAdmin(request.getSession())) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        switch (pathInfo) {
            case "/dashboard":
                showDashboard(request, response);
                break;
            case "/doctors":
                showDoctors(request, response);
                break;
            case "/patients":
                showPatients(request, response);
                break;
            case "/appointments":
                showAppointments(request, response);
                break;
            case "/add-doctor":
                showAddDoctor(request, response);
                break;
            case "/edit-doctor":
                showEditDoctor(request, response);
                break;
            case "/reports":
                showReports(request, response);
                break;
            case "/api/dashboard-stats":
                getDashboardStatsApi(request, response);
                break;
            case "/api/doctors":
                getDoctorsApi(request, response);
                break;
            case "/api/patients":
                getPatientsApi(request, response);
                break;
            case "/api/appointments":
                getAppointmentsApi(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in and is an admin
        if (!authService.isAdmin(request.getSession())) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        switch (pathInfo) {
            case "/add-doctor":
                handleAddDoctor(request, response);
                break;
            case "/update-doctor":
                handleUpdateDoctor(request, response);
                break;
            case "/delete-doctor":
                handleDeleteDoctor(request, response);
                break;
            case "/delete-patient":
                handleDeletePatient(request, response);
                break;
            case "/update-appointment-status":
                handleUpdateAppointmentStatus(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showDashboard(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Get statistics
        List<User> allUsers = userDAO.getAllUsers();
        List<Doctor> allDoctors = doctorDAO.getAllDoctors();
        List<Patient> allPatients = patientDAO.getAllPatients();
        List<Appointment> allAppointments = appointmentDAO.getAllAppointments();
        
        long totalUsers = allUsers.size();
        long totalDoctors = allDoctors.size();
        long totalPatients = allPatients.size();
        long totalAppointments = allAppointments.size();
        
        long pendingAppointments = allAppointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.PENDING)
                .count();
        long approvedAppointments = allAppointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.APPROVED)
                .count();
        long completedAppointments = allAppointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.COMPLETED)
                .count();
        
        // Get recent appointments
        List<Appointment> recentAppointments = allAppointments.size() > 10 ? 
                allAppointments.subList(0, 10) : allAppointments;

        request.setAttribute("totalUsers", totalUsers);
        request.setAttribute("totalDoctors", totalDoctors);
        request.setAttribute("totalPatients", totalPatients);
        request.setAttribute("totalAppointments", totalAppointments);
        request.setAttribute("pendingAppointments", pendingAppointments);
        request.setAttribute("approvedAppointments", approvedAppointments);
        request.setAttribute("completedAppointments", completedAppointments);
        request.setAttribute("recentAppointments", recentAppointments);
        
        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }

    private void showDoctors(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        List<Doctor> doctors = doctorDAO.getAllDoctors();
        List<Specialization> specializations = doctorDAO.getAllSpecializations();
        
        request.setAttribute("doctors", doctors);
        request.setAttribute("specializations", specializations);
        request.getRequestDispatcher("/WEB-INF/views/admin/doctors.jsp").forward(request, response);
    }

    private void showPatients(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        List<Patient> patients = patientDAO.getAllPatients();
        
        String searchTerm = request.getParameter("search");
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            patients = patientDAO.searchPatients(searchTerm.trim());
        }
        
        request.setAttribute("patients", patients);
        request.setAttribute("searchTerm", searchTerm);
        request.getRequestDispatcher("/WEB-INF/views/admin/patients.jsp").forward(request, response);
    }

    private void showAppointments(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        List<Appointment> appointments = appointmentDAO.getAllAppointments();
        
        String statusFilter = request.getParameter("status");
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            try {
                Appointment.AppointmentStatus status = Appointment.AppointmentStatus.valueOf(statusFilter.toUpperCase());
                appointments = appointmentDAO.getAppointmentsByStatus(status);
            } catch (IllegalArgumentException e) {
                // Invalid status, show all appointments
            }
        }
        
        request.setAttribute("appointments", appointments);
        request.setAttribute("selectedStatus", statusFilter);
        request.getRequestDispatcher("/WEB-INF/views/admin/appointments.jsp").forward(request, response);
    }

    private void showAddDoctor(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        List<Specialization> specializations = doctorDAO.getAllSpecializations();
        request.setAttribute("specializations", specializations);
        request.getRequestDispatcher("/WEB-INF/views/admin/add-doctor.jsp").forward(request, response);
    }

    private void showEditDoctor(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String doctorIdParam = request.getParameter("id");
        
        if (doctorIdParam == null || doctorIdParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/doctors");
            return;
        }

        try {
            int doctorId = Integer.parseInt(doctorIdParam);
            Doctor doctor = doctorDAO.getDoctorById(doctorId);
            
            if (doctor == null) {
                response.sendRedirect(request.getContextPath() + "/admin/doctors");
                return;
            }

            List<Specialization> specializations = doctorDAO.getAllSpecializations();
            request.setAttribute("doctor", doctor);
            request.setAttribute("specializations", specializations);
            request.getRequestDispatcher("/WEB-INF/views/admin/edit-doctor.jsp").forward(request, response);
            
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin/doctors");
        }
    }

    private void showReports(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Generate various reports
        List<Appointment> allAppointments = appointmentDAO.getAllAppointments();
        List<Doctor> allDoctors = doctorDAO.getAllDoctors();
        List<Patient> allPatients = patientDAO.getAllPatients();
        
        // Monthly appointment statistics
        Map<String, Long> monthlyStats = new HashMap<>();
        // Specialization statistics
        Map<String, Long> specializationStats = new HashMap<>();
        // Doctor performance
        Map<String, Long> doctorStats = new HashMap<>();
        
        // Calculate statistics
        for (Appointment appointment : allAppointments) {
            String month = appointment.getAppointmentDate().getMonth().name();
            monthlyStats.put(month, monthlyStats.getOrDefault(month, 0L) + 1);
            
            if (appointment.getDoctor() != null && appointment.getDoctor().getSpecialization() != null) {
                String specialization = appointment.getDoctor().getSpecialization().getName();
                specializationStats.put(specialization, specializationStats.getOrDefault(specialization, 0L) + 1);
            }
            
            if (appointment.getDoctor() != null) {
                String doctorName = appointment.getDoctorName();
                doctorStats.put(doctorName, doctorStats.getOrDefault(doctorName, 0L) + 1);
            }
        }
        
        request.setAttribute("monthlyStats", monthlyStats);
        request.setAttribute("specializationStats", specializationStats);
        request.setAttribute("doctorStats", doctorStats);
        request.setAttribute("totalAppointments", allAppointments.size());
        request.setAttribute("totalDoctors", allDoctors.size());
        request.setAttribute("totalPatients", allPatients.size());
        
        request.getRequestDispatcher("/WEB-INF/views/admin/reports.jsp").forward(request, response);
    }

    private void handleAddDoctor(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String phone = request.getParameter("phone");
        String specializationIdParam = request.getParameter("specializationId");
        String licenseNumber = request.getParameter("licenseNumber");
        String experienceYearsParam = request.getParameter("experienceYears");
        String qualification = request.getParameter("qualification");
        String consultationFeeParam = request.getParameter("consultationFee");
        String bio = request.getParameter("bio");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            // Validate input
            if (username == null || username.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty() ||
                firstName == null || firstName.trim().isEmpty() ||
                lastName == null || lastName.trim().isEmpty() ||
                specializationIdParam == null || specializationIdParam.trim().isEmpty() ||
                licenseNumber == null || licenseNumber.trim().isEmpty()) {
                
                result.put("success", false);
                result.put("message", "All required fields must be filled");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("error", "All required fields must be filled");
                    showAddDoctor(request, response);
                }
                return;
            }

            int specializationId = Integer.parseInt(specializationIdParam);
            int experienceYears = experienceYearsParam != null && !experienceYearsParam.trim().isEmpty() ? 
                    Integer.parseInt(experienceYearsParam) : 0;
            BigDecimal consultationFee = consultationFeeParam != null && !consultationFeeParam.trim().isEmpty() ? 
                    new BigDecimal(consultationFeeParam) : BigDecimal.ZERO;

            // Create user first
            User user = new User(username.trim(), email.trim(), null, User.UserRole.DOCTOR, 
                               firstName.trim(), lastName.trim(), phone != null ? phone.trim() : null);

            boolean userCreated = authService.registerUser(user, password);
            
            if (userCreated) {
                // Create doctor profile
                Doctor doctor = new Doctor(user.getId(), specializationId, licenseNumber.trim(), 
                                         experienceYears, qualification != null ? qualification.trim() : null, 
                                         consultationFee);
                doctor.setBio(bio != null ? bio.trim() : null);
                
                boolean doctorCreated = doctorDAO.createDoctor(doctor);
                
                if (doctorCreated) {
                    logger.info("Doctor added successfully: {}", username);
                    result.put("success", true);
                    result.put("message", "Doctor added successfully");
                    
                    if ("XMLHttpRequest".equals(isAjax)) {
                        sendJsonResponse(response, result);
                    } else {
                        request.setAttribute("success", "Doctor added successfully");
                        response.sendRedirect(request.getContextPath() + "/admin/doctors");
                    }
                } else {
                    result.put("success", false);
                    result.put("message", "Error creating doctor profile");
                    
                    if ("XMLHttpRequest".equals(isAjax)) {
                        sendJsonResponse(response, result);
                    } else {
                        request.setAttribute("error", "Error creating doctor profile");
                        showAddDoctor(request, response);
                    }
                }
            } else {
                result.put("success", false);
                result.put("message", "Failed to create user account. Username or email may already exist.");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("error", "Failed to create user account. Username or email may already exist.");
                    showAddDoctor(request, response);
                }
            }

        } catch (Exception e) {
            logger.error("Error adding doctor", e);
            result.put("success", false);
            result.put("message", "An error occurred while adding doctor");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                request.setAttribute("error", "An error occurred while adding doctor");
                showAddDoctor(request, response);
            }
        }
    }

    private void handleUpdateDoctor(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Implementation for updating doctor
        response.sendRedirect(request.getContextPath() + "/admin/doctors");
    }

    private void handleDeleteDoctor(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String doctorIdParam = request.getParameter("doctorId");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            if (doctorIdParam == null || doctorIdParam.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "Invalid doctor ID");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/doctors");
                }
                return;
            }

            int doctorId = Integer.parseInt(doctorIdParam);
            Doctor doctor = doctorDAO.getDoctorById(doctorId);
            
            if (doctor == null) {
                result.put("success", false);
                result.put("message", "Doctor not found");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/doctors");
                }
                return;
            }

            // Deactivate user account instead of deleting
            boolean deactivated = userDAO.deactivateUser(doctor.getUserId());

            if (deactivated) {
                logger.info("Doctor deactivated successfully: {}", doctorId);
                result.put("success", true);
                result.put("message", "Doctor deactivated successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to deactivate doctor");
            }

            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/doctors");
            }

        } catch (Exception e) {
            logger.error("Error deactivating doctor", e);
            result.put("success", false);
            result.put("message", "An error occurred while deactivating doctor");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/doctors");
            }
        }
    }

    private void handleDeletePatient(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Similar implementation for patient deletion
        response.sendRedirect(request.getContextPath() + "/admin/patients");
    }

    private void handleUpdateAppointmentStatus(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String appointmentIdParam = request.getParameter("appointmentId");
        String statusParam = request.getParameter("status");
        String notes = request.getParameter("notes");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            if (appointmentIdParam == null || statusParam == null) {
                result.put("success", false);
                result.put("message", "Invalid parameters");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/appointments");
                }
                return;
            }

            int appointmentId = Integer.parseInt(appointmentIdParam);
            Appointment.AppointmentStatus status = Appointment.AppointmentStatus.valueOf(statusParam.toUpperCase());

            boolean updated = appointmentDAO.updateAppointmentStatus(appointmentId, status, notes);

            if (updated) {
                result.put("success", true);
                result.put("message", "Appointment status updated successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to update appointment status");
            }

            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/appointments");
            }

        } catch (Exception e) {
            logger.error("Error updating appointment status", e);
            result.put("success", false);
            result.put("message", "An error occurred while updating appointment status");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/appointments");
            }
        }
    }

    // API endpoints
    private void getDashboardStatsApi(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        Map<String, Object> stats = new HashMap<>();
        
        List<User> allUsers = userDAO.getAllUsers();
        List<Doctor> allDoctors = doctorDAO.getAllDoctors();
        List<Patient> allPatients = patientDAO.getAllPatients();
        List<Appointment> allAppointments = appointmentDAO.getAllAppointments();
        
        stats.put("totalUsers", allUsers.size());
        stats.put("totalDoctors", allDoctors.size());
        stats.put("totalPatients", allPatients.size());
        stats.put("totalAppointments", allAppointments.size());
        
        long pendingAppointments = allAppointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.PENDING)
                .count();
        stats.put("pendingAppointments", pendingAppointments);
        
        sendJsonResponse(response, stats);
    }

    private void getDoctorsApi(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        List<Doctor> doctors = doctorDAO.getAllDoctors();
        sendJsonResponse(response, doctors);
    }

    private void getPatientsApi(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        List<Patient> patients = patientDAO.getAllPatients();
        sendJsonResponse(response, patients);
    }

    private void getAppointmentsApi(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        List<Appointment> appointments = appointmentDAO.getAllAppointments();
        sendJsonResponse(response, appointments);
    }

    private void sendJsonResponse(HttpServletResponse response, Object data) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), data);
    }
}