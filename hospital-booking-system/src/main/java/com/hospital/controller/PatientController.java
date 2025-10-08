package com.hospital.controller;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.model.Specialization;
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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "PatientController", urlPatterns = {"/patient/*"})
public class PatientController extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(PatientController.class);
    private AuthenticationService authService;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private AppointmentDAO appointmentDAO;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        authService = new AuthenticationService();
        patientDAO = new PatientDAO();
        doctorDAO = new DoctorDAO();
        appointmentDAO = new AppointmentDAO();
        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in and is a patient
        if (!authService.isPatient(request.getSession())) {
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
            case "/search-doctors":
                showSearchDoctors(request, response);
                break;
            case "/book-appointment":
                showBookAppointment(request, response);
                break;
            case "/appointments":
                showAppointments(request, response);
                break;
            case "/profile":
                showProfile(request, response);
                break;
            case "/api/doctors":
                getDoctorsApi(request, response);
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
        
        // Check if user is logged in and is a patient
        if (!authService.isPatient(request.getSession())) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        switch (pathInfo) {
            case "/book-appointment":
                handleBookAppointment(request, response);
                break;
            case "/update-profile":
                handleUpdateProfile(request, response);
                break;
            case "/cancel-appointment":
                handleCancelAppointment(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showDashboard(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User user = authService.getLoggedInUser(request.getSession());
        Patient patient = patientDAO.getPatientByUserId(user.getId());
        
        // Get recent appointments
        List<Appointment> recentAppointments = appointmentDAO.getAppointmentsByPatient(patient.getId());
        if (recentAppointments.size() > 5) {
            recentAppointments = recentAppointments.subList(0, 5);
        }
        
        // Get appointment statistics
        long pendingCount = recentAppointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.PENDING)
                .count();
        long approvedCount = recentAppointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.APPROVED)
                .count();
        long completedCount = recentAppointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.COMPLETED)
                .count();

        request.setAttribute("patient", patient);
        request.setAttribute("recentAppointments", recentAppointments);
        request.setAttribute("pendingCount", pendingCount);
        request.setAttribute("approvedCount", approvedCount);
        request.setAttribute("completedCount", completedCount);
        
        request.getRequestDispatcher("/WEB-INF/views/patient/dashboard.jsp").forward(request, response);
    }

    private void showSearchDoctors(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        List<Specialization> specializations = doctorDAO.getAllSpecializations();
        List<Doctor> doctors = doctorDAO.getAvailableDoctors();
        
        String specializationParam = request.getParameter("specialization");
        if (specializationParam != null && !specializationParam.trim().isEmpty()) {
            try {
                int specializationId = Integer.parseInt(specializationParam);
                doctors = doctorDAO.getDoctorsBySpecialization(specializationId);
            } catch (NumberFormatException e) {
                logger.warn("Invalid specialization parameter: {}", specializationParam);
            }
        }

        request.setAttribute("specializations", specializations);
        request.setAttribute("doctors", doctors);
        request.setAttribute("selectedSpecialization", specializationParam);
        
        request.getRequestDispatcher("/WEB-INF/views/patient/search-doctors.jsp").forward(request, response);
    }

    private void showBookAppointment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String doctorIdParam = request.getParameter("doctorId");
        
        if (doctorIdParam == null || doctorIdParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/patient/search-doctors");
            return;
        }

        try {
            int doctorId = Integer.parseInt(doctorIdParam);
            Doctor doctor = doctorDAO.getDoctorById(doctorId);
            
            if (doctor == null || !doctor.isAvailable()) {
                request.setAttribute("error", "Doctor not found or not available");
                response.sendRedirect(request.getContextPath() + "/patient/search-doctors");
                return;
            }

            request.setAttribute("doctor", doctor);
            request.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(request, response);
            
        } catch (NumberFormatException e) {
            logger.warn("Invalid doctor ID parameter: {}", doctorIdParam);
            response.sendRedirect(request.getContextPath() + "/patient/search-doctors");
        }
    }

    private void showAppointments(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User user = authService.getLoggedInUser(request.getSession());
        Patient patient = patientDAO.getPatientByUserId(user.getId());
        
        List<Appointment> appointments = appointmentDAO.getAppointmentsByPatient(patient.getId());
        
        request.setAttribute("appointments", appointments);
        request.getRequestDispatcher("/WEB-INF/views/patient/appointments.jsp").forward(request, response);
    }

    private void showProfile(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User user = authService.getLoggedInUser(request.getSession());
        Patient patient = patientDAO.getPatientByUserId(user.getId());
        
        request.setAttribute("patient", patient);
        request.getRequestDispatcher("/WEB-INF/views/patient/profile.jsp").forward(request, response);
    }

    private void handleBookAppointment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String doctorIdParam = request.getParameter("doctorId");
        String appointmentDate = request.getParameter("appointmentDate");
        String appointmentTime = request.getParameter("appointmentTime");
        String reasonForVisit = request.getParameter("reasonForVisit");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            // Validate input
            if (doctorIdParam == null || appointmentDate == null || appointmentTime == null || 
                reasonForVisit == null || reasonForVisit.trim().isEmpty()) {
                
                result.put("success", false);
                result.put("message", "All fields are required");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("error", "All fields are required");
                    request.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(request, response);
                }
                return;
            }

            int doctorId = Integer.parseInt(doctorIdParam);
            LocalDate date = LocalDate.parse(appointmentDate);
            LocalTime time = LocalTime.parse(appointmentTime);

            // Check if appointment date is in the future
            if (date.isBefore(LocalDate.now()) || 
                (date.isEqual(LocalDate.now()) && time.isBefore(LocalTime.now()))) {
                
                result.put("success", false);
                result.put("message", "Appointment date and time must be in the future");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("error", "Appointment date and time must be in the future");
                    request.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(request, response);
                }
                return;
            }

            // Check doctor availability
            if (!appointmentDAO.isDoctorAvailable(doctorId, date, time)) {
                result.put("success", false);
                result.put("message", "Doctor is not available at the selected time");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("error", "Doctor is not available at the selected time");
                    request.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(request, response);
                }
                return;
            }

            // Get patient
            User user = authService.getLoggedInUser(request.getSession());
            Patient patient = patientDAO.getPatientByUserId(user.getId());

            // Create appointment
            Appointment appointment = new Appointment(patient.getId(), doctorId, date, time, reasonForVisit.trim());
            boolean created = appointmentDAO.createAppointment(appointment);

            if (created) {
                logger.info("Appointment booked successfully: Patient {} with Doctor {}", patient.getId(), doctorId);
                result.put("success", true);
                result.put("message", "Appointment booked successfully! Please wait for doctor's approval.");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("success", "Appointment booked successfully! Please wait for doctor's approval.");
                    response.sendRedirect(request.getContextPath() + "/patient/appointments");
                }
            } else {
                result.put("success", false);
                result.put("message", "Failed to book appointment. Please try again.");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("error", "Failed to book appointment. Please try again.");
                    request.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(request, response);
                }
            }

        } catch (Exception e) {
            logger.error("Error booking appointment", e);
            result.put("success", false);
            result.put("message", "An error occurred while booking appointment. Please try again.");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                request.setAttribute("error", "An error occurred while booking appointment. Please try again.");
                request.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(request, response);
            }
        }
    }

    private void handleUpdateProfile(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Implementation for updating patient profile
        response.sendRedirect(request.getContextPath() + "/patient/profile");
    }

    private void handleCancelAppointment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String appointmentIdParam = request.getParameter("appointmentId");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            if (appointmentIdParam == null || appointmentIdParam.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "Invalid appointment ID");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    response.sendRedirect(request.getContextPath() + "/patient/appointments");
                }
                return;
            }

            int appointmentId = Integer.parseInt(appointmentIdParam);
            
            // Update appointment status to cancelled
            boolean updated = appointmentDAO.updateAppointmentStatus(appointmentId, 
                    Appointment.AppointmentStatus.CANCELLED, "Cancelled by patient");

            if (updated) {
                result.put("success", true);
                result.put("message", "Appointment cancelled successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to cancel appointment");
            }

            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/patient/appointments");
            }

        } catch (Exception e) {
            logger.error("Error cancelling appointment", e);
            result.put("success", false);
            result.put("message", "An error occurred while cancelling appointment");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                response.sendRedirect(request.getContextPath() + "/patient/appointments");
            }
        }
    }

    private void getDoctorsApi(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        String specializationParam = request.getParameter("specialization");
        List<Doctor> doctors;
        
        if (specializationParam != null && !specializationParam.trim().isEmpty()) {
            try {
                int specializationId = Integer.parseInt(specializationParam);
                doctors = doctorDAO.getDoctorsBySpecialization(specializationId);
            } catch (NumberFormatException e) {
                doctors = doctorDAO.getAvailableDoctors();
            }
        } else {
            doctors = doctorDAO.getAvailableDoctors();
        }

        sendJsonResponse(response, doctors);
    }

    private void getAppointmentsApi(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        User user = authService.getLoggedInUser(request.getSession());
        Patient patient = patientDAO.getPatientByUserId(user.getId());
        
        List<Appointment> appointments = appointmentDAO.getAppointmentsByPatient(patient.getId());
        sendJsonResponse(response, appointments);
    }

    private void sendJsonResponse(HttpServletResponse response, Object data) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), data);
    }
}