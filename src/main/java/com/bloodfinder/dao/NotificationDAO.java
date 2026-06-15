package com.bloodfinder.dao;

import com.bloodfinder.config.DBConnection;
import com.bloodfinder.model.Notification;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public boolean createNotification(Notification notification) {
        String sql = "INSERT INTO notifications (donor_id, request_id, message, is_read, timestamp) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, notification.getDonorId());
            pstmt.setInt(2, notification.getRequestId());
            pstmt.setString(3, notification.getMessage());
            pstmt.setInt(4, notification.isRead() ? 1 : 0);
            pstmt.setTimestamp(5, Timestamp.valueOf(notification.getTimestamp()));
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        notification.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating notification: " + e.getMessage());
        }
        return false;
    }

    public List<Notification> getNotificationsForDonor(int donorId) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE donor_id = ? ORDER BY timestamp DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, donorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToNotification(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching notifications for donor: " + e.getMessage());
        }
        return list;
    }

    public boolean markAsRead(int notificationId) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, notificationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error marking notification as read: " + e.getMessage());
            return false;
        }
    }

    public int getUnreadCountForDonor(int donorId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE donor_id = ? AND is_read = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, donorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error counting unread notifications: " + e.getMessage());
        }
        return 0;
    }

    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification notif = new Notification();
        notif.setId(rs.getInt("id"));
        notif.setDonorId(rs.getInt("donor_id"));
        notif.setRequestId(rs.getInt("request_id"));
        notif.setMessage(rs.getString("message"));
        notif.setRead(rs.getInt("is_read") == 1);
        notif.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        return notif;
    }
}
