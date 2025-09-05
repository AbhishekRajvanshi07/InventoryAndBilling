package com.inventory;

import java.sql.*;

public class CustomerDAO {

    public void addCustomer(String name, String phone, String email) {
        String sql = "INSERT INTO customers (name, phone, email) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, phone);
            stmt.setString(3, email);
            stmt.executeUpdate();
            System.out.println("✅ Customer added: " + name);
        } catch (SQLException e) {
            System.out.println("❌ Error adding customer: " + e.getMessage());
        }
    }

    public void listCustomers() {
        String sql = "SELECT * FROM customers";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n👥 Customers:");
            while (rs.next()) {
                System.out.println(rs.getInt("customer_id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getString("phone") + " | " +
                        rs.getString("email"));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error fetching customers: " + e.getMessage());
        }
    }

    // 🔹 Update Customer
    public void updateCustomer(int id, String name, String phone, String email) {
        String sql = "UPDATE customers SET name=?, phone=?, email=? WHERE customer_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, phone);
            stmt.setString(3, email);
            stmt.setInt(4, id);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Customer updated successfully!");
            } else {
                System.out.println("❌ Customer not found!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error updating customer: " + e.getMessage());
        }
    }

    // 🔹 Delete Customer
    public void deleteCustomer(int id) {
        String sql = "DELETE FROM customers WHERE customer_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                System.out.println("✅ Customer deleted successfully!");
            } else {
                System.out.println("❌ Customer not found!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error deleting customer: " + e.getMessage());
        }
    }

}
