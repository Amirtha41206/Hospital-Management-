package com.hospital.servlet;

import com.google.gson.Gson;
import com.hospital.dao.AppointmentDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.sql.Time;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/appointments/book")
public class BookAppointmentServlet extends HttpServlet {
    private AppointmentDAO appointmentDAO;
    private Gson gson;

    @Override
    public void init() {
        appointmentDAO = new AppointmentDAO();
        gson = new Gson();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Map<String, Object> result = new HashMap<>();

        if (session == null || session.getAttribute("patientId") == null) {
            result.put("success", false);
            result.put("message", "Please login to book an appointment");
            response.getWriter().write(gson.toJson(result));
            return;
        }

        try {
            int patientId = (Integer) session.getAttribute("patientId");
            int doctorId = Integer.parseInt(request.getParameter("doctorId"));
            Date appointmentDate = Date.valueOf(request.getParameter("appointmentDate"));
            Time appointmentTime = Time.valueOf(request.getParameter("appointmentTime") + ":00");
            String reason = request.getParameter("reason");

            int appointmentId = appointmentDAO.createAppointment(patientId, doctorId, appointmentDate, appointmentTime, reason);

            if (appointmentId > 0) {
                result.put("success", true);
                result.put("message", "Appointment booked successfully. Waiting for doctor's approval.");
                result.put("appointmentId", appointmentId);
            } else {
                result.put("success", false);
                result.put("message", "Failed to book appointment");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(result));
    }
}
