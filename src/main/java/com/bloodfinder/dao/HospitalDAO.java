package com.bloodfinder.dao;

import com.bloodfinder.config.DBConnection;
import com.bloodfinder.model.Hospital;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HospitalDAO {

    public boolean registerHospital(Hospital hospital, String password) {
        Connection conn = DBConnection.getConnection();
        String insertUserSql = "INSERT INTO users (username, password, role) VALUES (?, ?, 'HOSPITAL')";
        String insertHospitalSql = "INSERT INTO hospitals (username, name, address, latitude, longitude, contact_info) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtUser = conn.prepareStatement(insertUserSql)) {
                stmtUser.setString(1, hospital.getUsername());
                stmtUser.setString(2, password);
                stmtUser.executeUpdate();
            }

            try (PreparedStatement stmtHosp = conn.prepareStatement(insertHospitalSql)) {
                stmtHosp.setString(1, hospital.getUsername());
                stmtHosp.setString(2, hospital.getName());
                stmtHosp.setString(3, hospital.getAddress());
                stmtHosp.setDouble(4, hospital.getLatitude());
                stmtHosp.setDouble(5, hospital.getLongitude());
                stmtHosp.setString(6, hospital.getContactInfo());
                stmtHosp.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error registering hospital: " + e.getMessage());
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error on rollback: " + rollbackEx.getMessage());
            }
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                // Ignore
            }
        }
    }

    public Hospital getHospitalByUsername(String username) {
        String sql = "SELECT * FROM hospitals WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToHospital(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching hospital by username: " + e.getMessage());
        }
        return null;
    }

    public Hospital getHospitalById(int id) {
        String sql = "SELECT * FROM hospitals WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToHospital(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching hospital by id: " + e.getMessage());
        }
        return null;
    }

    public List<Hospital> getAllHospitals() {
        List<Hospital> list = new ArrayList<>();
        String sql = "SELECT * FROM hospitals";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                list.add(mapResultSetToHospital(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all hospitals: " + e.getMessage());
        }
        return list;
    }

    public boolean updateHospital(Hospital hospital) {
        String sql = "UPDATE hospitals SET name = ?, address = ?, latitude = ?, longitude = ?, contact_info = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, hospital.getName());
            pstmt.setString(2, hospital.getAddress());
            pstmt.setDouble(3, hospital.getLatitude());
            pstmt.setDouble(4, hospital.getLongitude());
            pstmt.setString(5, hospital.getContactInfo());
            pstmt.setInt(6, hospital.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating hospital: " + e.getMessage());
            return false;
        }
    }

    private Hospital mapResultSetToHospital(ResultSet rs) throws SQLException {
        Hospital hospital = new Hospital();
        hospital.setId(rs.getInt("id"));
        hospital.setUsername(rs.getString("username"));
        hospital.setName(rs.getString("name"));
        hospital.setAddress(rs.getString("address"));
        hospital.setLatitude(rs.getDouble("latitude"));
        hospital.setLongitude(rs.getDouble("longitude"));
        hospital.setContactInfo(rs.getString("contact_info"));
        return hospital;
    }

    /**
     * Authenticates a user against the users table.
     * Returns the user's role (DONOR, HOSPITAL, or null if invalid)
     */
    public String authenticate(String username, String password) {
        String sql = "SELECT role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
        }
        return null;
    }
}
