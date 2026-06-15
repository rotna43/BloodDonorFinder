package com.bloodfinder.dao;

import com.bloodfinder.config.DBConnection;
import com.bloodfinder.enums.BloodGroup;
import com.bloodfinder.enums.EmergencyLevel;
import com.bloodfinder.enums.RequestStatus;
import com.bloodfinder.model.BloodRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BloodRequestDAO {

    public boolean createRequest(BloodRequest request) {
        String sql = "INSERT INTO blood_requests (hospital_id, blood_group, bags_requested, emergency_level, status, request_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, request.getHospitalId());
            pstmt.setString(2, request.getBloodGroup().name());
            pstmt.setInt(3, request.getBagsRequested());
            pstmt.setString(4, request.getEmergencyLevel().name());
            pstmt.setString(5, request.getStatus().name());
            pstmt.setDate(6, Date.valueOf(request.getRequestDate()));
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        request.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating blood request: " + e.getMessage());
        }
        return false;
    }

    public BloodRequest getRequestById(int id) {
        String sql = "SELECT r.*, h.name as hospital_name FROM blood_requests r " +
                     "JOIN hospitals h ON r.hospital_id = h.id WHERE r.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBloodRequest(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching request by id: " + e.getMessage());
        }
        return null;
    }

    public List<BloodRequest> getAllRequests() {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT r.*, h.name as hospital_name FROM blood_requests r " +
                     "JOIN hospitals h ON r.hospital_id = h.id " +
                     "ORDER BY r.request_date DESC, r.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                list.add(mapResultSetToBloodRequest(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all requests: " + e.getMessage());
        }
        return list;
    }

    public List<BloodRequest> getRequestsByHospital(int hospitalId) {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT r.*, h.name as hospital_name FROM blood_requests r " +
                     "JOIN hospitals h ON r.hospital_id = h.id " +
                     "WHERE r.hospital_id = ? " +
                     "ORDER BY r.request_date DESC, r.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, hospitalId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToBloodRequest(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching requests by hospital: " + e.getMessage());
        }
        return list;
    }

    public boolean updateRequestStatus(int requestId, RequestStatus status) {
        String sql = "UPDATE blood_requests SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status.name());
            pstmt.setInt(2, requestId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating request status: " + e.getMessage());
            return false;
        }
    }

    private BloodRequest mapResultSetToBloodRequest(ResultSet rs) throws SQLException {
        BloodRequest req = new BloodRequest();
        req.setId(rs.getInt("id"));
        req.setHospitalId(rs.getInt("hospital_id"));
        req.setHospitalName(rs.getString("hospital_name"));
        req.setBloodGroup(BloodGroup.valueOf(rs.getString("blood_group")));
        req.setBagsRequested(rs.getInt("bags_requested"));
        req.setEmergencyLevel(EmergencyLevel.valueOf(rs.getString("emergency_level")));
        req.setStatus(RequestStatus.valueOf(rs.getString("status")));
        req.setRequestDate(rs.getDate("request_date").toLocalDate());
        return req;
    }
}
