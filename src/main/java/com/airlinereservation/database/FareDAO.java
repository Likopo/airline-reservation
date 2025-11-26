// FareDAO.java - UPDATED
package com.airlinereservation.database;

import com.airlinereservation.model.Fare;
import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class FareDAO {

    public List<Fare> getFaresByRoute(String source, String destination) throws SQLException {
        List<Fare> fares = new ArrayList<>();
        String sql = "SELECT * FROM \"FARE\" WHERE \"S_PLACE\" = ? AND \"D_PLACE\" = ? ORDER BY \"FARE\"";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, source);
            stmt.setString(2, destination);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Fare fare = extractFareFromResultSet(rs);
                    fares.add(fare);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving fares by route: " + e.getMessage());
            throw e;
        }
        return fares;
    }

    public List<Fare> getAllFares() throws SQLException {
        List<Fare> fares = new ArrayList<>();
        String sql = "SELECT * FROM \"FARE\" ORDER BY \"S_PLACE\", \"D_PLACE\"";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Fare fare = extractFareFromResultSet(rs);
                fares.add(fare);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all fares: " + e.getMessage());
            throw e;
        }
        return fares;
    }

    public void addFare(Fare fare) throws SQLException {
        String sql = "INSERT INTO \"FARE\" " +
                "(\"ROUTE_CODE\", \"S_PLACE\", \"VIA\", \"D_PLACE\", \"D_TIME\", \"A_TIME\", " +
                "\"F_CODE\", \"C_CODE\", \"FARE\") " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fare.getROUTE_CODE());
            stmt.setString(2, fare.getS_PLACE());
            stmt.setString(3, fare.getVIA());
            stmt.setString(4, fare.getD_PLACE());
            stmt.setTime(5, fare.getD_TIME() != null ? Time.valueOf(fare.getD_TIME()) : null);
            stmt.setTime(6, fare.getA_TIME() != null ? Time.valueOf(fare.getA_TIME()) : null);
            stmt.setString(7, fare.getF_CODE());
            stmt.setString(8, fare.getC_CODE());
            stmt.setDouble(9, fare.getFARE());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error adding fare: " + e.getMessage());
            throw e;
        }
    }

    public void updateFare(Fare fare) throws SQLException {
        String sql = "UPDATE \"FARE\" SET " +
                "\"S_PLACE\" = ?, \"VIA\" = ?, \"D_PLACE\" = ?, \"D_TIME\" = ?, \"A_TIME\" = ?, " +
                "\"F_CODE\" = ?, \"C_CODE\" = ?, \"FARE\" = ? " +
                "WHERE \"ROUTE_CODE\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fare.getS_PLACE());
            stmt.setString(2, fare.getVIA());
            stmt.setString(3, fare.getD_PLACE());
            stmt.setTime(4, fare.getD_TIME() != null ? Time.valueOf(fare.getD_TIME()) : null);
            stmt.setTime(5, fare.getA_TIME() != null ? Time.valueOf(fare.getA_TIME()) : null);
            stmt.setString(6, fare.getF_CODE());
            stmt.setString(7, fare.getC_CODE());
            stmt.setDouble(8, fare.getFARE());
            stmt.setString(9, fare.getROUTE_CODE());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No fare found with route code: " + fare.getROUTE_CODE());
            }
        } catch (SQLException e) {
            System.err.println("Error updating fare: " + e.getMessage());
            throw e;
        }
    }

    public void deleteFare(String routeCode) throws SQLException {
        String sql = "DELETE FROM \"FARE\" WHERE \"ROUTE_CODE\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, routeCode);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No fare found with route code: " + routeCode);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting fare: " + e.getMessage());
            throw e;
        }
    }

    private Fare extractFareFromResultSet(ResultSet rs) throws SQLException {
        Fare fare = new Fare();
        fare.setROUTE_CODE(rs.getString("ROUTE_CODE"));
        fare.setS_PLACE(rs.getString("S_PLACE"));
        fare.setVIA(rs.getString("VIA"));
        fare.setD_PLACE(rs.getString("D_PLACE"));

        Time dTime = rs.getTime("D_TIME");
        Time aTime = rs.getTime("A_TIME");

        fare.setD_TIME(dTime != null ? dTime.toLocalTime() : null);
        fare.setA_TIME(aTime != null ? aTime.toLocalTime() : null);

        fare.setF_CODE(rs.getString("F_CODE"));
        fare.setC_CODE(rs.getString("C_CODE"));
        fare.setFARE(rs.getDouble("FARE"));

        return fare;
    }
}