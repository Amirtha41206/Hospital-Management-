package com.hospital.servlet;

import com.google.gson.Gson;
import com.hospital.dao.DoctorDAO;
import com.hospital.dao.UserDAO;
import com.hospital.model.Doctor;
import com.hospital.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Time;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/admin/doctors")
public class AdminDoctorsServlet extends HttpServlet {
    private DoctorDAO doctorDAO;
    private UserDAO userDAO;
    private Gson gson;

    @Override
    public void init() {
        doctorDAO = new DoctorDAO();
        userDAO = new UserDAO();
        gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.getWriter().write("[]");
            return;
        }

        List<Doctor> doctors = doctorDAO.getAllDoctors();
        String json = gson.toJson(doctors);
        response.getWriter().write(json);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Map<String, Object> result = new HashMap<>();

        if (session == null || session.getAttribute("adminId") == null) {
            result.put("success", false);
            result.put("message", "Unauthorized");
            response.getWriter().write(gson.toJson(result));
            return;
        }

        try {
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String fullName = request.getParameter("fullName");
            String specialization = request.getParameter("specialization");
            String qualification = request.getParameter("qualification");
            String phone = request.getParameter("phone");
            Time startTime = Time.valueOf(request.getParameter("startTime") + ":00");
            Time endTime = Time.valueOf(request.getParameter("endTime") + ":00");

            // Check if email already exists
            if (userDAO.getUserByEmail(email) != null) {
                result.put("success", false);
                result.put("message", "Email already exists");
                response.getWriter().write(gson.toJson(result));
                return;
            }

            // Create user
            String passwordHash = PasswordUtil.hashPassword(password);
            int userId = userDAO.createUser(email, passwordHash, "DOCTOR");

            if (userId > 0) {
                // Create doctor profile
                int doctorId = doctorDAO.createDoctor(userId, fullName, specialization, qualification, 
                                                     phone, startTime, endTime);
                
                if (doctorId > 0) {
                    result.put("success", true);
                    result.put("message", "Doctor added successfully");
                    result.put("doctorId", doctorId);
                } else {
                    result.put("success", false);
                    result.put("message", "Failed to create doctor profile");
                }
            } else {
                result.put("success", false);
                result.put("message", "Failed to create user");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(result));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Map<String, Object> result = new HashMap<>();

        if (session == null || session.getAttribute("adminId") == null) {
            result.put("success", false);
            result.put("message", "Unauthorized");
            response.getWriter().write(gson.toJson(result));
            return;
        }

        try {
            int doctorId = Integer.parseInt(request.getParameter("doctorId"));
            String fullName = request.getParameter("fullName");
            String specialization = request.getParameter("specialization");
            String qualification = request.getParameter("qualification");
            String phone = request.getParameter("phone");

            boolean success = doctorDAO.updateDoctor(doctorId, fullName, specialization, qualification, phone);

            if (success) {
                result.put("success", true);
                result.put("message", "Doctor updated successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to update doctor");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(result));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Map<String, Object> result = new HashMap<>();

        if (session == null || session.getAttribute("adminId") == null) {
            result.put("success", false);
            result.put("message", "Unauthorized");
            response.getWriter().write(gson.toJson(result));
            return;
        }

        try {
            int doctorId = Integer.parseInt(request.getParameter("doctorId"));
            boolean success = doctorDAO.deleteDoctor(doctorId);

            if (success) {
                result.put("success", true);
                result.put("message", "Doctor deleted successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to delete doctor");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(result));
    }
}
