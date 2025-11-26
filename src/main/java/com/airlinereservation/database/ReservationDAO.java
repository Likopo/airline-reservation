// ReservationDAO.java - NEW FILE
package com.airlinereservation.database;

import java.sql.*;

public class ReservationDAO {

    public boolean cancelReservation(String pnr) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // First, get reservation details by PNR
            String selectSql = "SELECT * FROM reservations WHERE pnr = ?";
            String custName = null;
            String flightCode = null;
            String travelDate = null;

            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setString(1, pnr);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        custName = rs.getString("cust_name");
                        flightCode = rs.getString("flight_code");
                        travelDate = rs.getString("travel_date");
                    } else {
                        conn.rollback();
                        return false; // PNR not found
                    }
                }
            }

            // Delete from reservations table
            String deleteReservationSql = "DELETE FROM reservations WHERE pnr = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteReservationSql)) {
                deleteStmt.setString(1, pnr);
                int rowsAffected = deleteStmt.executeUpdate();
                if (rowsAffected == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // Update reserved seat count (decrement)
            String updateSeatSql = "UPDATE \"RESERVED SEAT\" SET \"T_RES_ECO_SEAT\" = \"T_RES_ECO_SEAT\" - 1 " +
                    "WHERE \"F_CODE\" = ? AND \"T_DATE\" = ? AND \"T_RES_ECO_SEAT\" > 0";

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSeatSql)) {
                updateStmt.setString(1, flightCode);
                updateStmt.setString(2, travelDate);
                updateStmt.executeUpdate();
            }

            // Log cancellation
            String insertCancelSql = "INSERT INTO \"CANCELATION\" " +
                    "(\"CUST_CODE\", \"CLASS\", \"S_NO\", \"DAYS LEFT\", \"HOURS LEFT\", \"BASIC AMMOUNT\", \"CANCELAMMOUNE\") " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement insertStmt = conn.prepareStatement(insertCancelSql)) {
                insertStmt.setString(1, custName);
                insertStmt.setString(2, "Economic"); // Default class
                insertStmt.setInt(3, 0); // Seat number
                insertStmt.setInt(4, 0); // Days left
                insertStmt.setInt(5, 0); // Hours left
                insertStmt.setDouble(6, 5000.0); // Basic amount
                insertStmt.setDouble(7, 500.0); // Cancellation amount
                insertStmt.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
            System.err.println("Error cancelling reservation: " + e.getMessage());
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    public String getReservationByPNR(String pnr) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE pnr = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pnr);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return String.format("PNR: %s, Passenger: %s, Flight: %s, Date: %s, Status: %s",
                            rs.getString("pnr"),
                            rs.getString("cust_name"),
                            rs.getString("flight_code"),
                            rs.getString("travel_date"),
                            rs.getString("status"));
                }
            }
        }
        return null;
    }
}