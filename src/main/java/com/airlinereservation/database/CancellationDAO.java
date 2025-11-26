// CancellationDAO.java - FIXED (handle time column properly)
package com.airlinereservation.database;

import com.airlinereservation.model.Cancellation;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class CancellationDAO {

    // New overloaded method that takes only customer name
    public boolean cancelTicket(String custCode) throws SQLException {
        // First, try to find the reservation details
        List<Cancellation> reservations = getPassengerByPNR(custCode);
        if (reservations.isEmpty()) {
            return false;
        }

        // Use the first reservation found
        Cancellation reservation = reservations.get(0);
        return cancelTicket(custCode, reservation.getCLASS(), reservation.getS_NO());
    }

    // Original method that requires three parameters
    public boolean cancelTicket(String custCode, String seatClass, int seatNo) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Delete from CUSTOMER DETAILS
            String deleteCustomerSql = "DELETE FROM \"CUSTOMER DETAILS\" WHERE \"CUST_NAME\" = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteCustomerSql)) {
                stmt.setString(1, custCode);
                int customerDeleted = stmt.executeUpdate();

                if (customerDeleted == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // 2. Update RESERVED SEAT (decrement seat count)
            String column = "Executive".equalsIgnoreCase(seatClass) ? "T_RES_EXE_SEAT" : "T_RES_ECO_SEAT";
            String updateSeatSql = "UPDATE \"RESERVED SEAT\" SET \"" + column + "\" = \"" + column + "\" - 1 " +
                    "WHERE \"" + column + "\" > 0";

            try (PreparedStatement stmt = conn.prepareStatement(updateSeatSql)) {
                stmt.executeUpdate();
            }

            // 3. Log cancellation in CANCELATION table - FIXED: Use proper data types
            String insertCancelSql = "INSERT INTO \"CANCELATION\" " +
                    "(\"CUST_CODE\", \"CLASS\", \"S_NO\", \"DAYS LEFT\", \"HOURS LEFT\", \"BASIC AMMOU NT\", \"CANCELAMMOUNE\") " +
                    "VALUES (?, ?, ?, ?, ?::time, ?::text, ?)";

            try (PreparedStatement stmt = conn.prepareStatement(insertCancelSql)) {
                stmt.setString(1, custCode);
                stmt.setString(2, seatClass);
                stmt.setInt(3, seatNo);
                stmt.setDate(4, java.sql.Date.valueOf(LocalDate.now())); // Use current date for DAYS LEFT
                stmt.setString(5, "00:00:00"); // Set to zero time for HOURS LEFT
                stmt.setString(6, "5000"); // BASIC AMMOU NT as text
                stmt.setDouble(7, 500.0); // CANCELAMMOUNE as numeric

                stmt.executeUpdate();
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
            System.err.println("Error cancelling ticket: " + e.getMessage());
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

    public List<Cancellation> getPassengerByPNR(String pnr) throws SQLException {
        List<Cancellation> cancellations = new ArrayList<>();

        // Updated query to join with customer details and reservations
        String sql = "SELECT cd.\"CUST_NAME\", cd.\"T_DATE\", cd.\"TEL_NO\", " +
                "rs.\"F_CODE\", rs.\"T_RES_ECO_SEAT\", rs.\"T_RES_EXE_SEAT\", " +
                "cd.\"CONCESSION\", cd.\"PROFESSION\" " +
                "FROM \"CUSTOMER DETAILS\" cd " +
                "LEFT JOIN \"RESERVED SEAT\" rs ON cd.\"T_DATE\" = rs.\"T_DATE\" " +
                "WHERE cd.\"CUST_NAME\" LIKE ? OR cd.\"TEL_NO\" LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + pnr + "%");
            stmt.setString(2, "%" + pnr + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cancellation cancellation = new Cancellation();
                    cancellation.setCUST_CODE(rs.getString("CUST_NAME"));
                    cancellation.setCLASS(determineClass(rs.getInt("T_RES_ECO_SEAT"), rs.getInt("T_RES_EXE_SEAT")));
                    cancellation.setS_NO(generateSeatNumber(rs.getInt("T_RES_ECO_SEAT"), rs.getInt("T_RES_EXE_SEAT")));

                    // Calculate days left until travel as integer
                    String travelDateStr = rs.getString("T_DATE");
                    if (travelDateStr != null) {
                        LocalDate travelDate = LocalDate.parse(travelDateStr);
                        LocalDate today = LocalDate.now();
                        long daysLeft = ChronoUnit.DAYS.between(today, travelDate);
                        cancellation.setDAYS_LEFT((int) Math.max(0, daysLeft));
                        cancellation.setHOURS_LEFT((int) (daysLeft * 24));
                    } else {
                        cancellation.setDAYS_LEFT(0);
                        cancellation.setHOURS_LEFT(0);
                    }

                    // Set fare amounts
                    cancellation.setBASIC_AMOUNT(calculateBaseAmount(
                            cancellation.getCLASS(),
                            rs.getString("CONCESSION")
                    ));
                    cancellation.setCANCEL_AMOUNT(calculateCancelAmount(
                            cancellation.getBASIC_AMOUNT(),
                            cancellation.getDAYS_LEFT()
                    ));

                    cancellations.add(cancellation);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving passenger by PNR: " + e.getMessage());
            throw e;
        }
        return cancellations;
    }

    public List<Cancellation> getAllReservations() throws SQLException {
        List<Cancellation> cancellations = new ArrayList<>();

        String sql = "SELECT cd.\"CUST_NAME\", cd.\"T_DATE\", cd.\"TEL_NO\", " +
                "rs.\"F_CODE\", rs.\"T_RES_ECO_SEAT\", rs.\"T_RES_EXE_SEAT\", " +
                "cd.\"CONCESSION\", cd.\"PROFESSION\" " +
                "FROM \"CUSTOMER DETAILS\" cd " +
                "LEFT JOIN \"RESERVED SEAT\" rs ON cd.\"T_DATE\" = rs.\"T_DATE\" " +
                "ORDER BY cd.\"CUST_NAME\"";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Cancellation cancellation = new Cancellation();
                cancellation.setCUST_CODE(rs.getString("CUST_NAME"));
                cancellation.setCLASS(determineClass(rs.getInt("T_RES_ECO_SEAT"), rs.getInt("T_RES_EXE_SEAT")));
                cancellation.setS_NO(generateSeatNumber(rs.getInt("T_RES_ECO_SEAT"), rs.getInt("T_RES_EXE_SEAT")));

                String travelDateStr = rs.getString("T_DATE");
                if (travelDateStr != null) {
                    LocalDate travelDate = LocalDate.parse(travelDateStr);
                    LocalDate today = LocalDate.now();
                    long daysLeft = ChronoUnit.DAYS.between(today, travelDate);
                    cancellation.setDAYS_LEFT((int) Math.max(0, daysLeft));
                    cancellation.setHOURS_LEFT((int) (daysLeft * 24));
                }

                cancellation.setBASIC_AMOUNT(calculateBaseAmount(
                        cancellation.getCLASS(),
                        rs.getString("CONCESSION")
                ));
                cancellation.setCANCEL_AMOUNT(calculateCancelAmount(
                        cancellation.getBASIC_AMOUNT(),
                        cancellation.getDAYS_LEFT()
                ));

                cancellations.add(cancellation);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all reservations: " + e.getMessage());
            throw e;
        }
        return cancellations;
    }

    private String determineClass(int ecoSeats, int exeSeats) {
        return ecoSeats > 0 ? "Economic" : "Executive";
    }

    private int generateSeatNumber(int ecoSeats, int exeSeats) {
        return Math.max(ecoSeats, exeSeats) + 1;
    }

    private double calculateBaseAmount(String seatClass, String concession) {
        double baseAmount = "Executive".equalsIgnoreCase(seatClass) ? 8000.0 : 4000.0;

        // Apply concession discounts
        switch (concession != null ? concession : "None") {
            case "Student":
                return baseAmount * 0.8;
            case "Senior Citizen":
                return baseAmount * 0.7;
            case "Cancer Patient":
                return baseAmount * 0.5;
            default:
                return baseAmount;
        }
    }

    private double calculateCancelAmount(double baseAmount, int daysLeft) {
        // Cancellation fee based on days left
        if (daysLeft >= 30) {
            return baseAmount * 0.1; // 10% fee
        } else if (daysLeft >= 15) {
            return baseAmount * 0.25; // 25% fee
        } else if (daysLeft >= 7) {
            return baseAmount * 0.5; // 50% fee
        } else if (daysLeft >= 3) {
            return baseAmount * 0.75; // 75% fee
        } else {
            return baseAmount; // 100% fee (no refund)
        }
    }
}