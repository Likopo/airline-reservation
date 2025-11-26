// FlightDAO.java - FIXED (F_CODE as integer)
package com.airlinereservation.database;

import com.airlinereservation.model.Flight;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FlightDAO {

    public void addFlight(Flight flight) throws SQLException {
        String sql = "INSERT INTO \"FLIGHT INFORMATION\" " +
                "(\"F_NAME\", \"F_CODE\", \"C_CODE\", \"T_EXE_SEAT_NO\", \"T_ECO_SEAT_NO\") " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, flight.getF_NAME());
            stmt.setInt(2, flight.getF_CODE());  // Changed to setInt
            stmt.setString(3, flight.getC_CODE());
            stmt.setInt(4, flight.getT_EXE_SEAT_NO());
            stmt.setInt(5, flight.getT_ECO_SEAT_NO());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error adding flight: " + e.getMessage());
            throw e;
        }
    }

    public void updateFlight(Flight flight) throws SQLException {
        String sql = "UPDATE \"FLIGHT INFORMATION\" " +
                "SET \"F_NAME\" = ?, \"C_CODE\" = ?, \"T_EXE_SEAT_NO\" = ?, \"T_ECO_SEAT_NO\" = ? " +
                "WHERE \"F_CODE\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, flight.getF_NAME());
            stmt.setString(2, flight.getC_CODE());
            stmt.setInt(3, flight.getT_EXE_SEAT_NO());
            stmt.setInt(4, flight.getT_ECO_SEAT_NO());
            stmt.setInt(5, flight.getF_CODE());  // Changed to setInt

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No flight found with code: " + flight.getF_CODE());
            }
        } catch (SQLException e) {
            System.err.println("Error updating flight: " + e.getMessage());
            throw e;
        }
    }

    public void deleteFlight(int fCode) throws SQLException {  // Changed parameter to int
        String sql = "DELETE FROM \"FLIGHT INFORMATION\" WHERE \"F_CODE\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, fCode);  // Changed to setInt

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No flight found with code: " + fCode);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting flight: " + e.getMessage());
            throw e;
        }
    }

    public List<Flight> getAllFlights() throws SQLException {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM \"FLIGHT INFORMATION\" ORDER BY \"F_CODE\"";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Flight flight = new Flight();
                flight.setF_NAME(rs.getString("F_NAME"));
                flight.setF_CODE(rs.getInt("F_CODE"));  // Changed to getInt
                flight.setC_CODE(rs.getString("C_CODE"));
                flight.setT_EXE_SEAT_NO(rs.getInt("T_EXE_SEAT_NO"));
                flight.setT_ECO_SEAT_NO(rs.getInt("T_ECO_SEAT_NO"));
                flights.add(flight);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving flights: " + e.getMessage());
            throw e;
        }
        return flights;
    }

    public Flight getFlightByCode(int fCode) throws SQLException {  // Changed parameter to int
        String sql = "SELECT * FROM \"FLIGHT INFORMATION\" WHERE \"F_CODE\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, fCode);  // Changed to setInt

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Flight flight = new Flight();
                    flight.setF_NAME(rs.getString("F_NAME"));
                    flight.setF_CODE(rs.getInt("F_CODE"));  // Changed to getInt
                    flight.setC_CODE(rs.getString("C_CODE"));
                    flight.setT_EXE_SEAT_NO(rs.getInt("T_EXE_SEAT_NO"));
                    flight.setT_ECO_SEAT_NO(rs.getInt("T_ECO_SEAT_NO"));
                    return flight;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving flight by code: " + e.getMessage());
            throw e;
        }
        return null;
    }
}