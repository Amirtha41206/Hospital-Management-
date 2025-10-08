package com.hospital.servlet;

import com.google.gson.Gson;
import com.hospital.dao.AppointmentDAO;
import com.hospital.model.Appointment;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/doctor/appointments")
public class DoctorAppointmentsServlet extends HttpServlet {
    private AppointmentDAO appointmentDAO;
    private Gson gson;

    @Override
    public void init() {
        appointmentDAO = new AppointmentDAO();
        gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("doctorId") == null) {
            response.getWriter().write("[]");
            return;
        }

        int doctorId = (Integer) session.getAttribute("doctorId");
        List<Appointment> appointments = appointmentDAO.getAppointmentsByDoctorId(doctorId);

        String json = gson.toJson(appointments);
        response.getWriter().write(json);
    }
}
