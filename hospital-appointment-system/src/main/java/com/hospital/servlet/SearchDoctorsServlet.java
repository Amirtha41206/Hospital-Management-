package com.hospital.servlet;

import com.google.gson.Gson;
import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/doctors/search")
public class SearchDoctorsServlet extends HttpServlet {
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

        String specialization = request.getParameter("specialization");
        List<Doctor> doctors;

        if (specialization != null && !specialization.trim().isEmpty()) {
            doctors = doctorDAO.searchDoctorsBySpecialization(specialization);
        } else {
            doctors = doctorDAO.getAllDoctors();
        }

        String json = gson.toJson(doctors);
        response.getWriter().write(json);
    }
}
