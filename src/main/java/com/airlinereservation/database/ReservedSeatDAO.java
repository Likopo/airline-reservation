// ReservedSeatDAO.java - ENHANCED VERSION
package com.airlinereservation.database;

import com.airlinereservation.model.Customer;
import com.airlinereservation.model.ReservationResult;

import java.sql.*;
import java.time.LocalDate;

public class ReservedSeatDAO {

    public ReservationResult reserveSeatWithDetails(String route, String seatClass,
                                                    String seatPref, LocalDate travelDate,
                                                    Customer customer, double fare) {
        try {
            String flightCode = mapRouteToFlightCode(route);
            String dateStr = travelDate.toString();

            // Check seat availability with preference
            SeatAvailability availability = checkSeatAvailabilityWithPreference(
                    flightCode, seatClass, seatPref, dateStr);

            if (availability.isAvailable()) {
                // Reserve the seat
                boolean reserved = reserveSpecificSeat(flightCode, seatClass,
                        availability.getSeatNumber(), dateStr);

                if (reserved) {
                    // Save customer and reservation details
                    String pnr = saveReservationDetails(customer, flightCode, seatClass,
                            availability.getSeatNumber(), fare, dateStr);

                    return new ReservationResult(true, false, 0,
                            availability.getSeatNumber(), pnr);
                }
            } else {
                // Add to waiting list
                int waitingNumber = addToWaitingList(flightCode, dateStr, customer, fare);
                return new ReservationResult(false, true, waitingNumber, null, null);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database error during reservation: " + e.getMessage());
        }

        return new ReservationResult(false, false, 0, null, null);
    }

    public boolean reserveSeat(String route, String seatClass, String seatPref, LocalDate travelDate) {
        try {
            // Map route to flight code (TEXT type, as per your schema)
            String flightCode = mapRouteToFlightCode(route);
            String dateStr = travelDate.toString();

            if (!isSeatAvailable(flightCode, seatClass, dateStr)) {
                addToWaitingList(flightCode, dateStr);
                return false;
            }

            // Update reserved seat count
            String column = "Economic".equalsIgnoreCase(seatClass)
                    ? "T_RES_ECO_SEAT"
                    : "T_RES_EXE_SEAT";

            String sql = "UPDATE \"RESERVED SEAT\" SET \"" + column + "\" = \"" + column + "\" + 1 " +
                    "WHERE \"F_CODE\" = ? AND \"T_DATE\" = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, flightCode);
                stmt.setString(2, dateStr);
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private SeatAvailability checkSeatAvailabilityWithPreference(String flightCode,
                                                                 String seatClass,
                                                                 String seatPref,
                                                                 String date) throws SQLException {
        String sql = "SELECT rs.\"T_RES_ECO_SEAT\", rs.\"T_RES_EXE_SEAT\", " +
                "f.\"T_ECO_SEAT_NO\", f.\"T_EXE_SEAT_NO\" " +
                "FROM \"RESERVED SEAT\" rs " +
                "JOIN \"FLIGHT INFORMATION\" f ON rs.\"F_CODE\" = f.\"F_CODE\"::TEXT " +
                "WHERE rs.\"F_CODE\" = ? AND rs.\"T_DATE\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, flightCode);
            stmt.setString(2, date);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int reservedEco = rs.getInt("T_RES_ECO_SEAT");
                    int totalEco = rs.getInt("T_ECO_SEAT_NO");
                    int reservedExe = rs.getInt("T_RES_EXE_SEAT");
                    int totalExe = rs.getInt("T_EXE_SEAT_NO");

                    boolean isAvailable = "Economic".equalsIgnoreCase(seatClass)
                            ? reservedEco < totalEco
                            : reservedExe < totalExe;

                    if (isAvailable) {
                        // Generate seat number based on preference
                        String seatNumber = generateSeatNumber(seatClass, seatPref,
                                "Economic".equalsIgnoreCase(seatClass) ? reservedEco : reservedExe);
                        return new SeatAvailability(true, seatNumber);
                    }
                }
            }
        }
        return new SeatAvailability(false, null);
    }

    private boolean isSeatAvailable(String flightCode, String seatClass, String date) throws SQLException {
        String sql = "SELECT " +
                "rs.\"T_RES_ECO_SEAT\", rs.\"T_RES_EXE_SEAT\", " +
                "f.\"T_ECO_SEAT_NO\", f.\"T_EXE_SEAT_NO\" " +
                "FROM \"RESERVED SEAT\" rs " +
                "JOIN \"FLIGHT INFORMATION\" f ON rs.\"F_CODE\" = f.\"F_CODE\"::TEXT " +
                "WHERE rs.\"F_CODE\" = ? AND rs.\"T_DATE\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, flightCode);
            stmt.setString(2, date);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int reservedEco = rs.getInt("T_RES_ECO_SEAT");
                    int totalEco = rs.getInt("T_ECO_SEAT_NO");
                    int reservedExe = rs.getInt("T_RES_EXE_SEAT");
                    int totalExe = rs.getInt("T_EXE_SEAT_NO");

                    return "Economic".equalsIgnoreCase(seatClass)
                            ? reservedEco < totalEco
                            : reservedExe < totalExe;
                }
            }
        }
        return false; // No matching flight/date
    }

    private String generateSeatNumber(String seatClass, String preference, int currentCount) {
        String classCode = "Economic".equalsIgnoreCase(seatClass) ? "E" : "X";
        String prefCode = preference.substring(0, 1).toUpperCase();
        return classCode + prefCode + String.format("%02d", currentCount + 1);
    }

    private boolean reserveSpecificSeat(String flightCode, String seatClass,
                                        String seatNumber, String date) throws SQLException {
        String column = "Economic".equalsIgnoreCase(seatClass) ? "T_RES_ECO_SEAT" : "T_RES_EXE_SEAT";

        String sql = "UPDATE \"RESERVED SEAT\" SET \"" + column + "\" = \"" + column + "\" + 1 " +
                "WHERE \"F_CODE\" = ? AND \"T_DATE\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, flightCode);
            stmt.setString(2, date);
            return stmt.executeUpdate() > 0;
        }
    }

    private String saveReservationDetails(Customer customer, String flightCode,
                                          String seatClass, String seatNumber,
                                          double fare, String date) throws SQLException {
        String pnr = generatePNR(customer, flightCode);

        String sql = "INSERT INTO reservations (pnr, cust_name, flight_code, seat_class, " +
                "seat_number, fare, travel_date, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pnr);
            stmt.setString(2, customer.getCustName());
            stmt.setString(3, flightCode);
            stmt.setString(4, seatClass);
            stmt.setString(5, seatNumber);
            stmt.setDouble(6, fare);
            stmt.setString(7, date);
            stmt.setString(8, "CONFIRMED");
            stmt.executeUpdate();
        }

        return pnr;
    }

    private String generatePNR(Customer customer, String flightCode) {
        return customer.getCustName().substring(0, 3).toUpperCase() +
                flightCode +
                System.currentTimeMillis() % 10000;
    }

    private void addToWaitingList(String flightCode, String date) {
        try {
            String sql = "UPDATE \"RESERVED SEAT\" SET \"WAITING_NO\" = \"WAITING_NO\" + 1 " +
                    "WHERE \"F_CODE\" = ? AND \"T_DATE\" = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, flightCode);
                stmt.setString(2, date);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int addToWaitingList(String flightCode, String date, Customer customer, double fare) throws SQLException {
        String sql = "UPDATE \"RESERVED SEAT\" SET \"WAITING_NO\" = \"WAITING_NO\" + 1 " +
                "WHERE \"F_CODE\" = ? AND \"T_DATE\" = ? RETURNING \"WAITING_NO\"";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, flightCode);
            stmt.setString(2, date);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int waitingNo = rs.getInt("WAITING_NO");

                    // Save waiting list entry
                    saveWaitingListEntry(flightCode, date, customer, fare, waitingNo);
                    return waitingNo;
                }
            }
        }
        return 0;
    }

    private void saveWaitingListEntry(String flightCode, String date, Customer customer,
                                      double fare, int waitingNo) throws SQLException {
        String sql = "INSERT INTO waiting_list (flight_code, travel_date, cust_name, " +
                "fare, waiting_number) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, flightCode);
            stmt.setString(2, date);
            stmt.setString(3, customer.getCustName());
            stmt.setDouble(4, fare);
            stmt.setInt(5, waitingNo);
            stmt.executeUpdate();
        }
    }

    private String mapRouteToFlightCode(String route) {
        return switch (route) {
            case "Delhi → Goa" -> "101";
            case "Mumbai → Bangalore" -> "202";
            case "Goa → Delhi" -> "303";
            case "Delhi → Mumbai" -> "404";
            case "Bangalore → Delhi" -> "505";
            case "Chennai → Kolkata" -> "606";
            default -> "101";
        };
    }

    // Helper class for seat availability
    private static class SeatAvailability {
        private boolean available;
        private String seatNumber;

        public SeatAvailability(boolean available, String seatNumber) {
            this.available = available;
            this.seatNumber = seatNumber;
        }

        public boolean isAvailable() { return available; }
        public String getSeatNumber() { return seatNumber; }
    }
}