package com.hospital.servlet;

import com.google.gson.Gson;
import com.hospital.dao.DoctorDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Time;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/doctor/update-availability")
public class UpdateDoctorAvailabilityServlet extends HttpServlet {
    private DoctorDAO doctorDAO;
    private Gson gson;

    @Override
    public void init() {
        doctorDAO = new DoctorDAO();
        gson = new Gson();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Map<String, Object> result = new HashMap<>();

        if (session == null || session.getAttribute("doctorId") == null) {
            result.put("success", false);
            result.put("message", "Unauthorized");
            response.getWriter().write(gson.toJson(result));
            return;
        }

        try {
            int doctorId = (Integer) session.getAttribute("doctorId");
            Time startTime = Time.valueOf(request.getParameter("startTime") + ":00");
            Time endTime = Time.valueOf(request.getParameter("endTime") + ":00");

            boolean success = doctorDAO.updateAvailability(doctorId, startTime, endTime);

            if (success) {
                result.put("success", true);
                result.put("message", "Availability updated successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to update availability");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(result));
    }
}
