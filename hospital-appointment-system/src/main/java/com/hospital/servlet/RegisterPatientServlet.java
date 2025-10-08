package com.hospital.servlet;

import com.hospital.dao.PatientDAO;
import com.hospital.dao.UserDAO;
import com.hospital.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public class RegisterPatientServlet extends HttpServlet {
    private UserDAO userDAO;
    private PatientDAO patientDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
        patientDAO = new PatientDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String fullName = request.getParameter("fullName");
        int age = Integer.parseInt(request.getParameter("age"));
        String gender = request.getParameter("gender");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");

        // Check if email already exists
        if (userDAO.getUserByEmail(email) != null) {
            response.sendRedirect("register.html?error=Email already exists");
            return;
        }

        // Hash password
        String passwordHash = PasswordUtil.hashPassword(password);

        // Create user
        int userId = userDAO.createUser(email, passwordHash, "PATIENT");

        if (userId > 0) {
            // Create patient profile
            int patientId = patientDAO.createPatient(userId, fullName, age, gender, phone, address);
            
            if (patientId > 0) {
                response.sendRedirect("login.html?success=Registration successful. Please login.");
            } else {
                response.sendRedirect("register.html?error=Failed to create patient profile");
            }
        } else {
            response.sendRedirect("register.html?error=Registration failed");
        }
    }
}
