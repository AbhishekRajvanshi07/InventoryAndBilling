package com.inventory;

import java.sql.*;

public class SupplierDAO {

    public void addSupplier(String name, String contact, String email) {
        String sql = "INSERT INTO suppliers (name, contact, email) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, contact);
            stmt.setString(3, email);
            stmt.executeUpdate();
            System.out.println("✅ Supplier added: " + name);
        } catch (SQLException e) {
            System.out.println("❌ Error adding supplier: " + e.getMessage());
        }
    }

    public void listSuppliers() {
        String sql = "SELECT * FROM suppliers";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n📦 Suppliers:");
            while (rs.next()) {
                System.out.println(rs.getInt("supplier_id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getString("contact") + " | " +
                        rs.getString("email"));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error fetching suppliers: " + e.getMessage());
        }
    }
}
