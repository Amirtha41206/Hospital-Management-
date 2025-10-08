package com.hospital.servlet;

import com.google.gson.Gson;
import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/admin/patients")
public class AdminPatientsServlet extends HttpServlet {
    private PatientDAO patientDAO;
    private Gson gson;

    @Override
    public void init() {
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
            response.getWriter().write("[]");
            return;
        }

        List<Patient> patients = patientDAO.getAllPatients();
        String json = gson.toJson(patients);
        response.getWriter().write(json);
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
            int patientId = Integer.parseInt(request.getParameter("patientId"));
            boolean success = patientDAO.deletePatient(patientId);

            if (success) {
                result.put("success", true);
                result.put("message", "Patient deleted successfully");
            } else {
                result.put("success", false);
                result.put("message", "Failed to delete patient");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(result));
    }
}
