// CustomerDAO.java - UPDATED
package com.airlinereservation.database;

import com.airlinereservation.model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public void addCustomer(Customer cust) throws SQLException {
        String sql = "INSERT INTO \"CUSTOMER DETAILS\" " +
                "(\"T_DATE\", \"CUST_NAME\", \"FATHER_NAME\", \"GENDER\", \"D_O_B\", \"ADDRESS\", " +
                "\"TEL_NO\", \"PROFESSION\", \"SECURITY\", \"CONCESSION\") " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cust.getTDate());
            stmt.setString(2, cust.getCustName());
            stmt.setString(3, cust.getFatherName());
            stmt.setString(4, cust.getGender());
            stmt.setDate(5, cust.getDob() != null ? Date.valueOf(cust.getDob()) : null);
            stmt.setString(6, cust.getAddress());
            stmt.setString(7, cust.getTelNo());
            stmt.setString(8, cust.getProfession());
            stmt.setString(9, cust.getSecurity());
            stmt.setString(10, cust.getConcession());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error adding customer: " + e.getMessage());
            throw e;
        }
    }

    public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM \"CUSTOMER DETAILS\" ORDER BY \"CUST_NAME\"";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Customer customer = new Customer();
                customer.setTDate(rs.getString("T_DATE"));
                customer.setCustName(rs.getString("CUST_NAME"));
                customer.setFatherName(rs.getString("FATHER_NAME"));
                customer.setGender(rs.getString("GENDER"));
                customer.setDob(rs.getDate("D_O_B") != null ? rs.getDate("D_O_B").toLocalDate() : null);
                customer.setAddress(rs.getString("ADDRESS"));
                customer.setTelNo(rs.getString("TEL_NO"));
                customer.setProfession(rs.getString("PROFESSION"));
                customer.setSecurity(rs.getString("SECURITY"));
                customer.setConcession(rs.getString("CONCESSION"));
                customers.add(customer);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving customers: " + e.getMessage());
            throw e;
        }
        return customers;
    }

    public Customer getCustomerByName(String name) throws SQLException {
        String sql = "SELECT * FROM \"CUSTOMER DETAILS\" WHERE \"CUST_NAME\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Customer customer = new Customer();
                    customer.setTDate(rs.getString("T_DATE"));
                    customer.setCustName(rs.getString("CUST_NAME"));
                    customer.setFatherName(rs.getString("FATHER_NAME"));
                    customer.setGender(rs.getString("GENDER"));
                    customer.setDob(rs.getDate("D_O_B") != null ? rs.getDate("D_O_B").toLocalDate() : null);
                    customer.setAddress(rs.getString("ADDRESS"));
                    customer.setTelNo(rs.getString("TEL_NO"));
                    customer.setProfession(rs.getString("PROFESSION"));
                    customer.setSecurity(rs.getString("SECURITY"));
                    customer.setConcession(rs.getString("CONCESSION"));
                    return customer;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving customer by name: " + e.getMessage());
            throw e;
        }
        return null;
    }

    public void updateCustomer(Customer customer) throws SQLException {
        String sql = "UPDATE \"CUSTOMER DETAILS\" SET " +
                "\"FATHER_NAME\" = ?, \"GENDER\" = ?, \"D_O_B\" = ?, \"ADDRESS\" = ?, " +
                "\"TEL_NO\" = ?, \"PROFESSION\" = ?, \"SECURITY\" = ?, \"CONCESSION\" = ? " +
                "WHERE \"CUST_NAME\" = ? AND \"T_DATE\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, customer.getFatherName());
            stmt.setString(2, customer.getGender());
            stmt.setDate(3, customer.getDob() != null ? Date.valueOf(customer.getDob()) : null);
            stmt.setString(4, customer.getAddress());
            stmt.setString(5, customer.getTelNo());
            stmt.setString(6, customer.getProfession());
            stmt.setString(7, customer.getSecurity());
            stmt.setString(8, customer.getConcession());
            stmt.setString(9, customer.getCustName());
            stmt.setString(10, customer.getTDate());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No customer found with name: " + customer.getCustName());
            }
        } catch (SQLException e) {
            System.err.println("Error updating customer: " + e.getMessage());
            throw e;
        }
    }

    public void deleteCustomer(String custName, String tDate) throws SQLException {
        String sql = "DELETE FROM \"CUSTOMER DETAILS\" WHERE \"CUST_NAME\" = ? AND \"T_DATE\" = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, custName);
            stmt.setString(2, tDate);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No customer found with name: " + custName + " and travel date: " + tDate);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting customer: " + e.getMessage());
            throw e;
        }
    }
}