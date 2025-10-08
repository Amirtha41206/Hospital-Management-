package com.hospital.controller;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;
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
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "AuthController", urlPatterns = {"/auth/*"})
public class AuthController extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private AuthenticationService authService;
    private PatientDAO patientDAO;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        authService = new AuthenticationService();
        patientDAO = new PatientDAO();
        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        switch (pathInfo) {
            case "/login":
                showLoginPage(request, response);
                break;
            case "/register":
                showRegisterPage(request, response);
                break;
            case "/logout":
                handleLogout(request, response);
                break;
            case "/profile":
                showProfile(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        switch (pathInfo) {
            case "/login":
                handleLogin(request, response);
                break;
            case "/register":
                handleRegister(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showLoginPage(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // If user is already logged in, redirect to dashboard
        if (authService.isUserLoggedIn(request.getSession())) {
            User user = authService.getLoggedInUser(request.getSession());
            redirectToDashboard(response, user.getRole());
            return;
        }
        
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    private void showRegisterPage(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // If user is already logged in, redirect to dashboard
        if (authService.isUserLoggedIn(request.getSession())) {
            User user = authService.getLoggedInUser(request.getSession());
            redirectToDashboard(response, user.getRole());
            return;
        }
        
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String usernameOrEmail = request.getParameter("usernameOrEmail");
        String password = request.getParameter("password");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            User user = authService.authenticate(usernameOrEmail, password);
            
            if (user != null) {
                authService.createUserSession(request.getSession(), user);
                logger.info("User logged in successfully: {}", user.getUsername());
                
                result.put("success", true);
                result.put("message", "Login successful");
                result.put("role", user.getRole().name());
                result.put("redirectUrl", getDashboardUrl(user.getRole()));
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    redirectToDashboard(response, user.getRole());
                }
            } else {
                result.put("success", false);
                result.put("message", "Invalid username/email or password");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("error", "Invalid username/email or password");
                    request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                }
            }
        } catch (Exception e) {
            logger.error("Error during login", e);
            result.put("success", false);
            result.put("message", "An error occurred during login. Please try again.");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                request.setAttribute("error", "An error occurred during login. Please try again.");
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            }
        }
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String phone = request.getParameter("phone");
        String dateOfBirth = request.getParameter("dateOfBirth");
        String gender = request.getParameter("gender");
        String address = request.getParameter("address");
        String isAjax = request.getHeader("X-Requested-With");

        Map<String, Object> result = new HashMap<>();

        try {
            // Validate input
            if (username == null || username.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty() ||
                firstName == null || firstName.trim().isEmpty() ||
                lastName == null || lastName.trim().isEmpty()) {
                
                result.put("success", false);
                result.put("message", "All required fields must be filled");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("error", "All required fields must be filled");
                    request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                }
                return;
            }

            // Check password confirmation
            if (!password.equals(confirmPassword)) {
                result.put("success", false);
                result.put("message", "Passwords do not match");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("error", "Passwords do not match");
                    request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                }
                return;
            }

            // Create user
            User user = new User(username.trim(), email.trim(), null, User.UserRole.PATIENT, 
                               firstName.trim(), lastName.trim(), phone != null ? phone.trim() : null);

            boolean userCreated = authService.registerUser(user, password);
            
            if (userCreated) {
                // Create patient profile
                Patient patient = new Patient();
                patient.setUserId(user.getId());
                
                if (dateOfBirth != null && !dateOfBirth.trim().isEmpty()) {
                    patient.setDateOfBirth(LocalDate.parse(dateOfBirth));
                }
                
                if (gender != null && !gender.trim().isEmpty()) {
                    patient.setGender(Patient.Gender.valueOf(gender.toUpperCase()));
                }
                
                patient.setAddress(address != null ? address.trim() : null);
                
                boolean patientCreated = patientDAO.createPatient(patient);
                
                if (patientCreated) {
                    logger.info("Patient registered successfully: {}", username);
                    result.put("success", true);
                    result.put("message", "Registration successful! Please login.");
                    
                    if ("XMLHttpRequest".equals(isAjax)) {
                        sendJsonResponse(response, result);
                    } else {
                        request.setAttribute("success", "Registration successful! Please login.");
                        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                    }
                } else {
                    result.put("success", false);
                    result.put("message", "Error creating patient profile. Please try again.");
                    
                    if ("XMLHttpRequest".equals(isAjax)) {
                        sendJsonResponse(response, result);
                    } else {
                        request.setAttribute("error", "Error creating patient profile. Please try again.");
                        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                    }
                }
            } else {
                result.put("success", false);
                result.put("message", "Registration failed. Username or email may already exist.");
                
                if ("XMLHttpRequest".equals(isAjax)) {
                    sendJsonResponse(response, result);
                } else {
                    request.setAttribute("error", "Registration failed. Username or email may already exist.");
                    request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                }
            }
        } catch (Exception e) {
            logger.error("Error during registration", e);
            result.put("success", false);
            result.put("message", "An error occurred during registration. Please try again.");
            
            if ("XMLHttpRequest".equals(isAjax)) {
                sendJsonResponse(response, result);
            } else {
                request.setAttribute("error", "An error occurred during registration. Please try again.");
                request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            }
        }
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        authService.logout(request.getSession());
        response.sendRedirect(request.getContextPath() + "/auth/login");
    }

    private void showProfile(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        if (!authService.isUserLoggedIn(request.getSession())) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        User user = authService.getLoggedInUser(request.getSession());
        request.setAttribute("user", user);
        request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
    }

    private void redirectToDashboard(HttpServletResponse response, User.UserRole role) throws IOException {
        response.sendRedirect(getDashboardUrl(role));
    }

    private String getDashboardUrl(User.UserRole role) {
        switch (role) {
            case ADMIN:
                return "/hospital/admin/dashboard";
            case DOCTOR:
                return "/hospital/doctor/dashboard";
            case PATIENT:
                return "/hospital/patient/dashboard";
            default:
                return "/hospital/auth/login";
        }
    }

    private void sendJsonResponse(HttpServletResponse response, Map<String, Object> data) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), data);
    }
}