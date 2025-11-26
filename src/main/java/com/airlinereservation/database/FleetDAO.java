// FleetDAO.java - UPDATED
package com.airlinereservation.database;

import com.airlinereservation.model.Fleet;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FleetDAO {

    public List<Fleet> getAllFleet() throws SQLException {
        List<Fleet> fleetList = new ArrayList<>();
        String sql = "SELECT * FROM \"FLEET INFORMATION\" ORDER BY \"NO_AIRCRAFT\"";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Fleet fleet = new Fleet();
                fleet.setNO_AIRCRAFT(rs.getString("NO_AIRCRAFT"));
                fleet.setCLUB_PRE_CAPACITY(rs.getString("CLUB_PRE_CAPACITY"));
                fleet.setECO_CAPACITY(rs.getString("ECO_CAPACITY"));
                fleet.setENGINE_TYPE(rs.getString("ENGINE_TYPE"));
                fleet.setCRUISE_SPEED(rs.getString("CRUISESPEED"));
                fleet.setAIR_LENGTH(rs.getString("AIR_LENGTH"));
                fleet.setWING_SPAN(rs.getString("WING_SPAN"));
                fleetList.add(fleet);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving fleet information: " + e.getMessage());
            throw e;
        }
        return fleetList;
    }

    public void addFleet(Fleet fleet) throws SQLException {
        String sql = "INSERT INTO \"FLEET INFORMATION\" " +
                "(\"NO_AIRCRAFT\", \"CLUB_PRE_CAPACITY\", \"ECO_CAPACITY\", \"ENGINE_TYPE\", " +
                "\"CRUISESPEED\", \"AIR_LENGTH\", \"WING_SPAN\") " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fleet.getNO_AIRCRAFT());
            stmt.setString(2, fleet.getCLUB_PRE_CAPACITY());
            stmt.setString(3, fleet.getECO_CAPACITY());
            stmt.setString(4, fleet.getENGINE_TYPE());
            stmt.setString(5, fleet.getCRUISE_SPEED());
            stmt.setString(6, fleet.getAIR_LENGTH());
            stmt.setString(7, fleet.getWING_SPAN());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error adding fleet: " + e.getMessage());
            throw e;
        }
    }

    public void updateFleet(Fleet fleet) throws SQLException {
        String sql = "UPDATE \"FLEET INFORMATION\" SET " +
                "\"CLUB_PRE_CAPACITY\" = ?, \"ECO_CAPACITY\" = ?, \"ENGINE_TYPE\" = ?, " +
                "\"CRUISESPEED\" = ?, \"AIR_LENGTH\" = ?, \"WING_SPAN\" = ? " +
                "WHERE \"NO_AIRCRAFT\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fleet.getCLUB_PRE_CAPACITY());
            stmt.setString(2, fleet.getECO_CAPACITY());
            stmt.setString(3, fleet.getENGINE_TYPE());
            stmt.setString(4, fleet.getCRUISE_SPEED());
            stmt.setString(5, fleet.getAIR_LENGTH());
            stmt.setString(6, fleet.getWING_SPAN());
            stmt.setString(7, fleet.getNO_AIRCRAFT());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No fleet found with aircraft number: " + fleet.getNO_AIRCRAFT());
            }
        } catch (SQLException e) {
            System.err.println("Error updating fleet: " + e.getMessage());
            throw e;
        }
    }

    public void deleteFleet(String aircraftNo) throws SQLException {
        String sql = "DELETE FROM \"FLEET INFORMATION\" WHERE \"NO_AIRCRAFT\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, aircraftNo);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No fleet found with aircraft number: " + aircraftNo);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting fleet: " + e.getMessage());
            throw e;
        }
    }
}