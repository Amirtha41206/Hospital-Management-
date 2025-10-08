package com.hospital.servlet;

import com.google.gson.Gson;
import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.dao.PatientDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/admin/reports")
public class AdminReportsServlet extends HttpServlet {
    private AppointmentDAO appointmentDAO;
    private DoctorDAO doctorDAO;
    private PatientDAO patientDAO;
    private Gson gson;

    @Override
    public void init() {
        appointmentDAO = new AppointmentDAO();
        doctorDAO = new DoctorDAO();
        patientDAO = new PatientDAO();
        gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.getWriter().write("{}");
            return;
        }

        Map<String, Object> reports = new HashMap<>();
        
        // Get counts
        reports.put("totalDoctors", doctorDAO.getAllDoctors().size());
        reports.put("totalPatients", patientDAO.getAllPatients().size());
        reports.put("totalAppointments", appointmentDAO.getAllAppointments().size());
        reports.put("pendingAppointments", appointmentDAO.getAppointmentCountByStatus("PENDING"));
        reports.put("approvedAppointments", appointmentDAO.getAppointmentCountByStatus("APPROVED"));
        reports.put("declinedAppointments", appointmentDAO.getAppointmentCountByStatus("DECLINED"));
        reports.put("completedAppointments", appointmentDAO.getAppointmentCountByStatus("COMPLETED"));

        String json = gson.toJson(reports);
        response.getWriter().write(json);
    }
}
