package com.bloodfinder.dao;

import com.bloodfinder.config.DBConnection;
import com.bloodfinder.enums.BloodGroup;
import com.bloodfinder.model.Donor;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DonorDAO {

    public boolean registerDonor(Donor donor, String password) {
        Connection conn = DBConnection.getConnection();
        String insertUserSql = "INSERT INTO users (username, password, role) VALUES (?, ?, 'DONOR')";
        String insertDonorSql = "INSERT INTO donors (username, name, blood_group, last_donation_date, latitude, longitude, contact_info) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtUser = conn.prepareStatement(insertUserSql)) {
                stmtUser.setString(1, donor.getUsername());
                stmtUser.setString(2, password);
                stmtUser.executeUpdate();
            }

            try (PreparedStatement stmtDonor = conn.prepareStatement(insertDonorSql)) {
                stmtDonor.setString(1, donor.getUsername());
                stmtDonor.setString(2, donor.getName());
                stmtDonor.setString(3, donor.getBloodGroup().name());
                
                if (donor.getLastDonationDate() != null) {
                    stmtDonor.setString(4, donor.getLastDonationDate().toString());
                } else {
                    stmtDonor.setNull(4, Types.VARCHAR);
                }
                
                stmtDonor.setDouble(5, donor.getLatitude());
                stmtDonor.setDouble(6, donor.getLongitude());
                stmtDonor.setString(7, donor.getContactInfo());
                stmtDonor.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error registering donor: " + e.getMessage());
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

    public Donor getDonorByUsername(String username) {
        String sql = "SELECT * FROM donors WHERE username = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDonor(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching donor by username: " + e.getMessage());
        }
        return null;
    }

    public Donor getDonorById(int id) {
        String sql = "SELECT * FROM donors WHERE id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDonor(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching donor by id: " + e.getMessage());
        }
        return null;
    }

    public List<Donor> getAllDonors() {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT * FROM donors";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                list.add(mapResultSetToDonor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all donors: " + e.getMessage());
        }
        return list;
    }

    public boolean updateDonor(Donor donor) {
        String sql = "UPDATE donors SET name = ?, blood_group = ?, last_donation_date = ?, latitude = ?, longitude = ?, contact_info = ? WHERE id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, donor.getName());
            pstmt.setString(2, donor.getBloodGroup().name());
            
            if (donor.getLastDonationDate() != null) {
                pstmt.setString(3, donor.getLastDonationDate().toString());
            } else {
                pstmt.setNull(3, Types.VARCHAR);
            }
            
            pstmt.setDouble(4, donor.getLatitude());
            pstmt.setDouble(5, donor.getLongitude());
            pstmt.setString(6, donor.getContactInfo());
            pstmt.setInt(7, donor.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating donor: " + e.getMessage());
            return false;
        }
    }

    public boolean updateLastDonationDate(int donorId, LocalDate date) {
        String sql = "UPDATE donors SET last_donation_date = ? WHERE id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, date.toString());
            pstmt.setInt(2, donorId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating donor last donation date: " + e.getMessage());
            return false;
        }
    }

    private Donor mapResultSetToDonor(ResultSet rs) throws SQLException {
        Donor donor = new Donor();
        donor.setId(rs.getInt("id"));
        donor.setUsername(rs.getString("username"));
        donor.setName(rs.getString("name"));
        donor.setBloodGroup(BloodGroup.valueOf(rs.getString("blood_group")));
        
        // Read date as string for SQLite compatibility
        String dateStr = rs.getString("last_donation_date");
        if (dateStr != null && !dateStr.isEmpty()) {
            try {
                donor.setLastDonationDate(LocalDate.parse(dateStr));
            } catch (Exception e) {
                // Try SQL Date format as fallback
                try {
                    Date dbDate = rs.getDate("last_donation_date");
                    if (dbDate != null) {
                        donor.setLastDonationDate(dbDate.toLocalDate());
                    }
                } catch (Exception e2) {
                    System.err.println("Warning: Could not parse date '" + dateStr + "' for donor " + donor.getName());
                }
            }
        }
        
        donor.setLatitude(rs.getDouble("latitude"));
        donor.setLongitude(rs.getDouble("longitude"));
        donor.setContactInfo(rs.getString("contact_info"));
        return donor;
    }
}
