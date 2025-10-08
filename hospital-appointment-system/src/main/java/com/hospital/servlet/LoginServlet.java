package com.hospital.servlet;

import com.hospital.dao.*;
import com.hospital.model.*;
import com.hospital.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private UserDAO userDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private AdminDAO adminDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
        patientDAO = new PatientDAO();
        doctorDAO = new DoctorDAO();
        adminDAO = new AdminDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        User user = userDAO.getUserByEmail(email);

        if (user != null && PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            // Create session
            HttpSession session = request.getSession();
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("email", user.getEmail());
            session.setAttribute("role", user.getRole());

            // Get role-specific information
            String fullName = "";
            int roleId = 0;

            switch (user.getRole()) {
                case "PATIENT":
                    Patient patient = patientDAO.getPatientByUserId(user.getUserId());
                    if (patient != null) {
                        fullName = patient.getFullName();
                        roleId = patient.getPatientId();
                        session.setAttribute("patientId", roleId);
                    }
                    break;
                case "DOCTOR":
                    Doctor doctor = doctorDAO.getDoctorByUserId(user.getUserId());
                    if (doctor != null) {
                        fullName = doctor.getFullName();
                        roleId = doctor.getDoctorId();
                        session.setAttribute("doctorId", roleId);
                    }
                    break;
                case "ADMIN":
                    Admin admin = adminDAO.getAdminByUserId(user.getUserId());
                    if (admin != null) {
                        fullName = admin.getFullName();
                        roleId = admin.getAdminId();
                        session.setAttribute("adminId", roleId);
                    }
                    break;
            }

            session.setAttribute("fullName", fullName);

            // Redirect to appropriate dashboard
            switch (user.getRole()) {
                case "PATIENT":
                    response.sendRedirect("patient-dashboard.html");
                    break;
                case "DOCTOR":
                    response.sendRedirect("doctor-dashboard.html");
                    break;
                case "ADMIN":
                    response.sendRedirect("admin-dashboard.html");
                    break;
            }
        } else {
            response.sendRedirect("login.html?error=Invalid email or password");
        }
    }
}
