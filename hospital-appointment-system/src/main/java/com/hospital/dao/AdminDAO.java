package com.hospital.dao;

import com.hospital.model.Admin;
import com.hospital.util.DatabaseConnection;

import java.sql.*;

public class AdminDAO {

    public Admin getAdminByUserId(int userId) {
        String query = "SELECT * FROM admin WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Admin admin = new Admin();
                admin.setAdminId(rs.getInt("admin_id"));
                admin.setUserId(rs.getInt("user_id"));
                admin.setFullName(rs.getString("full_name"));
                admin.setPhone(rs.getString("phone"));
                return admin;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
