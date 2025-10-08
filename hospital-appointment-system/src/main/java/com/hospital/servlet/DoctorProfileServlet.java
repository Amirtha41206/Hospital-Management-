package com.hospital.servlet;

import com.google.gson.Gson;
import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/api/doctor/profile")
public class DoctorProfileServlet extends HttpServlet {
    private DoctorDAO doctorDAO;
    private Gson gson;

    @Override
    public void init() {
        doctorDAO = new DoctorDAO();
        gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("doctorId") == null) {
            response.getWriter().write("{}");
            return;
        }

        int doctorId = (Integer) session.getAttribute("doctorId");
        Doctor doctor = doctorDAO.getDoctorById(doctorId);

        String json = gson.toJson(doctor);
        response.getWriter().write(json);
    }
}
