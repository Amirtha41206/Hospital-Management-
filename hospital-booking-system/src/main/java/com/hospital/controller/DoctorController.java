package com.hospital.controller;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.User;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "DoctorController", urlPatterns = {"/doctor/*"})
public class DoctorController extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(DoctorController.class);
    private AuthenticationService authService;
    private DoctorDAO doctorDAO;
    private AppointmentDAO appointmentDAO;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        authService = new AuthenticationService();
        doctorDAO = new DoctorDAO();
        appointmentDAO = new AppointmentDAO();
        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in and is a doctor
        if (!authService.isDoctor(request.getSession())) {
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
            case "/appointments":
                showAppointments(request, response);
                break;
            case "/profile":
                showProfile(request, response);
                break;
            case "/schedule":
                showSchedule(request, response);
                break;
            case "/api/appointments":
                getAppointmentsApi(request, response);
                break;
            case "/api/appointment-details":
                getAppointmentDetailsApi(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in and is a doctor
        if (!authService.isDoctor(request.getSession())) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        switch (pathInfo) {
            case "/approve-appointment":
                handleApproveAppointment(request, response);
                break;
            case "/decline-appointment":
                handleDeclineAppointment(request, response);
                break;
            case "/complete-appointment":
                handleCompleteAppointment(request, response);
                break;
            case "/update-availability":
                handleUpdateAvailability(request, response);
                break;
            case "/update-profile":
                handleUpdateProfile(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showDashboard(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User user = authService.getLoggedInUser(request.getSession());
        Doctor doctor = doctorDAO.getDoctorByUserId(user.getId());
        
        if (doctor == null) {
            logger.error("Doctor profile not found for user: {}", user.getId());
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        // Get appointment statistics
        List<Appointment> allAppointments = appointmentDAO.getAppointmentsByDoctor(doctor.getId());
        List<Appointment> pendingAppointments = appointmentDAO.getAppointmentsByStatus(Appointment.AppointmentStatus.PENDING)
                .stream()
                .filter(a -> a.getDoctorId() == doctor.getId())
                .toList();
        List<Appointment> todayAppointments = allAppointments.stream()
                .filter(a -> a.getAppointmentDate().isEqual(java.time.LocalDate.now()))
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.APPROVED)
                .toList();
        
        long totalAppointments = allAppointments.size();
        long pendingCount = pendingAppointments.size();
        long todayCount = todayAppointments.size();
        long completedCount = allAppointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.COMPLETED)
                .count();

        request.setAttribute("doctor", doctor);
        request.setAttribute("totalAppointments", totalAppointments);
        request.setAttribute("pendingCount", pendingCount);
        request.setAttribute("todayCount", todayCount);
        request.setAttribute("completedCount", completedCount);
        request.setAttribute("pendingAppointments", pendingAppointments.size() > 5 ? pendingAppointments.subList(0, 5) : pendingAppointments);
        request.setAttribute("todayAppointments", todayAppointments);
        
        request.getRequestDispatcher("/WEB-INF/views/doctor/dashboard.jsp").forward(request, response);
    }

    private void showAppointments(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User user = authService.getLoggedInUser(request.getSession());
        Doctor doctor = doctorDAO.getDoctorByUserId(user.getId());
        
        String statusFilter = request.getParameter("status");
        List<Appointment> appointments;
        
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            try {
                Appointment.AppointmentStatus status = Appointment.AppointmentStatus.valueOf(statusFilter.toUpperCase());
                appointments = appointmentDAO.getAppointmentsByStatus(status)
                        .stream()
                        .filter(a -> a.getDoctorId() == doctor.getId())
                        .toList();
            } catch (IllegalArgumentException e) {
                appointments = appointmentDAO.getAppointmentsByDoctor(doctor.getId());
            }
        } else {
            appointments = appointmentDAO.getAppointmentsByDoctor(doctor.getId());
        }
        
        request.setAttribute("appointments", appointments);
        request.setAttribute("selectedStatus", statusFilter);
        request.getRequestDispatcher("/WEB-INF/views/doctor/appointments.jsp").forward(request, response);
    }

    private void showProfile(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User user = authService.getLoggedInUser(request.getSession());
        Doctor doctor = doctorDAO.getDoctorByUserId(user.getId());
        
        request.setAttribute("doctor", doctor);
        request.setAttribute("specializations", doctorDAO.getAllSpecializations());
        request.getRequestDispatcher("/WEB-INF/views/doctor/profile.jsp").forward(request, response);
    }

    private void showSchedule(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User user = authService.getLoggedInUser(request.getSession());
        Doctor doctor = doctorDAO.getDoctorByUserId(user.getId());
        
        // Get upcoming approved appointments
        List<Appointment> upcomingAppointments = appointmentDAO.getAppointmentsByDoctor(doctor.getId())
                .stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.APPROVED)
                .filter(a -> a.getAppointmentDate().isAfter(java.time.LocalDate.now()) || 
                           (a.getAppointmentDate().isEqual(java.time.LocalDate.now()) && 
                            a.getAppointmentTime().isAfter(java.time.LocalTime.now())))
                .toList();
        
        request.setAttribute("doctor", doctor);
        request.setAttribute("upcomingAppointments", upcomingAppointments);
        request.getRequestDispatcher("/WEB-INF/views/doctor/schedule.jsp").forward(request, response);
    }

    private void handleApproveAppointment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String appointmentIdParam = request.getParameter("appointmentId");
        String doctorNotes = request.getParameter("doctorNotes");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            if (appointmentIdParam == null || appointmentIdParam.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "Invalid appointment ID");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    response.sendRedirect(request.getContextPath() + "/doctor/appointments");
                }
                return;
            }

            int appointmentId = Integer.parseInt(appointmentIdParam);
            
            // Verify appointment belongs to this doctor
            Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
            User user = authService.getLoggedInUser(request.getSession());
            Doctor doctor = doctorDAO.getDoctorByUserId(user.getId());
            
            if (appointment == null || appointment.getDoctorId() != doctor.getId()) {
                result.put("success", false);
                result.put("message", "Appointment not found or access denied");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    response.sendRedirect(request.getContextPath() + "/doctor/appointments");
                }
                return;
            }

            boolean updated = appointmentDAO.updateAppointmentStatus(appointmentId, 
                    Appointment.AppointmentStatus.APPROVED, doctorNotes);

            if (updated) {
                logger.info("Appointment approved by doctor: {}", appointmentId);
                result.put("success", true);
                result.put("message", "Appointment approved successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to approve appointment");
            }

            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/doctor/appointments");
            }

        } catch (Exception e) {
            logger.error("Error approving appointment", e);
            result.put("success", false);
            result.put("message", "An error occurred while approving appointment");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/doctor/appointments");
            }
        }
    }

    private void handleDeclineAppointment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String appointmentIdParam = request.getParameter("appointmentId");
        String reason = request.getParameter("reason");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            if (appointmentIdParam == null || appointmentIdParam.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "Invalid appointment ID");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    response.sendRedirect(request.getContextPath() + "/doctor/appointments");
                }
                return;
            }

            int appointmentId = Integer.parseInt(appointmentIdParam);
            
            // Verify appointment belongs to this doctor
            Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
            User user = authService.getLoggedInUser(request.getSession());
            Doctor doctor = doctorDAO.getDoctorByUserId(user.getId());
            
            if (appointment == null || appointment.getDoctorId() != doctor.getId()) {
                result.put("success", false);
                result.put("message", "Appointment not found or access denied");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    response.sendRedirect(request.getContextPath() + "/doctor/appointments");
                }
                return;
            }

            String doctorNotes = "Declined" + (reason != null && !reason.trim().isEmpty() ? ": " + reason.trim() : "");
            boolean updated = appointmentDAO.updateAppointmentStatus(appointmentId, 
                    Appointment.AppointmentStatus.DECLINED, doctorNotes);

            if (updated) {
                logger.info("Appointment declined by doctor: {}", appointmentId);
                result.put("success", true);
                result.put("message", "Appointment declined successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to decline appointment");
            }

            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/doctor/appointments");
            }

        } catch (Exception e) {
            logger.error("Error declining appointment", e);
            result.put("success", false);
            result.put("message", "An error occurred while declining appointment");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/doctor/appointments");
            }
        }
    }

    private void handleCompleteAppointment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String appointmentIdParam = request.getParameter("appointmentId");
        String doctorNotes = request.getParameter("doctorNotes");
        String prescription = request.getParameter("prescription");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            if (appointmentIdParam == null || appointmentIdParam.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "Invalid appointment ID");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    response.sendRedirect(request.getContextPath() + "/doctor/appointments");
                }
                return;
            }

            int appointmentId = Integer.parseInt(appointmentIdParam);
            
            // Verify appointment belongs to this doctor
            Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
            User user = authService.getLoggedInUser(request.getSession());
            Doctor doctor = doctorDAO.getDoctorByUserId(user.getId());
            
            if (appointment == null || appointment.getDoctorId() != doctor.getId()) {
                result.put("success", false);
                result.put("message", "Appointment not found or access denied");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    response.sendRedirect(request.getContextPath() + "/doctor/appointments");
                }
                return;
            }

            // Update appointment status to completed
            boolean statusUpdated = appointmentDAO.updateAppointmentStatus(appointmentId, 
                    Appointment.AppointmentStatus.COMPLETED, doctorNotes);
            
            // Update prescription if provided
            if (prescription != null && !prescription.trim().isEmpty()) {
                appointmentDAO.updateAppointmentPrescription(appointmentId, prescription.trim());
            }

            if (statusUpdated) {
                logger.info("Appointment completed by doctor: {}", appointmentId);
                result.put("success", true);
                result.put("message", "Appointment completed successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to complete appointment");
            }

            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/doctor/appointments");
            }

        } catch (Exception e) {
            logger.error("Error completing appointment", e);
            result.put("success", false);
            result.put("message", "An error occurred while completing appointment");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/doctor/appointments");
            }
        }
    }

    private void handleUpdateAvailability(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String isAvailableParam = request.getParameter("isAvailable");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            User user = authService.getLoggedInUser(request.getSession());
            Doctor doctor = doctorDAO.getDoctorByUserId(user.getId());
            
            boolean isAvailable = "true".equals(isAvailableParam);
            boolean updated = doctorDAO.updateDoctorAvailability(doctor.getId(), isAvailable);

            if (updated) {
                result.put("success", true);
                result.put("message", "Availability updated successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to update availability");
            }

            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/doctor/profile");
            }

        } catch (Exception e) {
            logger.error("Error updating doctor availability", e);
            result.put("success", false);
            result.put("message", "An error occurred while updating availability");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/doctor/profile");
            }
        }
    }

    private void handleUpdateProfile(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Implementation for updating doctor profile
        response.sendRedirect(request.getContextPath() + "/doctor/profile");
    }

    private void getAppointmentsApi(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        User user = authService.getLoggedInUser(request.getSession());
        Doctor doctor = doctorDAO.getDoctorByUserId(user.getId());
        
        String statusFilter = request.getParameter("status");
        List<Appointment> appointments;
        
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            try {
                Appointment.AppointmentStatus status = Appointment.AppointmentStatus.valueOf(statusFilter.toUpperCase());
                appointments = appointmentDAO.getAppointmentsByStatus(status)
                        .stream()
                        .filter(a -> a.getDoctorId() == doctor.getId())
                        .toList();
            } catch (IllegalArgumentException e) {
                appointments = appointmentDAO.getAppointmentsByDoctor(doctor.getId());
            }
        } else {
            appointments = appointmentDAO.getAppointmentsByDoctor(doctor.getId());
        }
        
        sendJsonResponse(response, appointments);
    }

    private void getAppointmentDetailsApi(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        String appointmentIdParam = request.getParameter("id");
        
        if (appointmentIdParam == null || appointmentIdParam.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Appointment ID is required");
            return;
        }

        try {
            int appointmentId = Integer.parseInt(appointmentIdParam);
            Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
            
            // Verify appointment belongs to this doctor
            User user = authService.getLoggedInUser(request.getSession());
            Doctor doctor = doctorDAO.getDoctorByUserId(user.getId());
            
            if (appointment == null || appointment.getDoctorId() != doctor.getId()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Appointment not found");
                return;
            }
            
            sendJsonResponse(response, appointment);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid appointment ID");
        }
    }

    private void sendJsonResponse(HttpServletResponse response, Object data) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), data);
    }
}