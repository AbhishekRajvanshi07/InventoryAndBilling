package com.inventory;

import java.sql.*;

public class ProductDAO {

    public void listProducts() {
        String sql = "SELECT * FROM products";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n📦 Products:");
            while (rs.next()) {
                int id = rs.getInt("product_id");
                String name = rs.getString("name");
                String category = rs.getString("category");
                double price = rs.getDouble("price");
                int stock = rs.getInt("stock_quantity");
                System.out.printf("%d | %s | %s | %.2f | Stock: %d\n",
                        id, name, category, price, stock);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error fetching products: " + e.getMessage());
        }
    }

    public void addProduct(String name, String category, double price, int stock, int supplierId) {
        String sql = "INSERT INTO products (name, category, price, stock_quantity, supplier_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, category);
            stmt.setDouble(3, price);
            stmt.setInt(4, stock);
            stmt.setInt(5, supplierId);

            stmt.executeUpdate();
            System.out.println("✅ Product added: " + name);
        } catch (SQLException e) {
            System.out.println("❌ Error adding product: " + e.getMessage());
        }
    }

    // 🔹 Get product stock
    public int getStock(int productId) {
        String sql = "SELECT stock_quantity FROM products WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("stock_quantity");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error fetching stock: " + e.getMessage());
        }
        return -1; // not found
    }

    // 🔹 Reduce stock after billing
    public boolean reduceStock(int productId, int qty) {
        int currentStock = getStock(productId);
        if (currentStock == -1) {
            System.out.println("❌ Product not found!");
            return false;
        }
        if (qty > currentStock) {
            System.out.println("❌ Not enough stock! Available: " + currentStock);
            return false;
        }

        String sql = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, qty);
            stmt.setInt(2, productId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Error updating stock: " + e.getMessage());
            return false;
        }
    }

    // 🔹 Update Product
    public void updateProduct(int id, String name, String category, double price, int stock) {
        String sql = "UPDATE products SET name=?, category=?, price=?, stock_quantity=? WHERE product_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, category);
            stmt.setDouble(3, price);
            stmt.setInt(4, stock);
            stmt.setInt(5, id);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Product updated successfully!");
            } else {
                System.out.println("❌ Product not found!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error updating product: " + e.getMessage());
        }
    }

    // 🔹 Delete Product
    public void deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE product_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                System.out.println("✅ Product deleted successfully!");
            } else {
                System.out.println("❌ Product not found!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error deleting product: " + e.getMessage());
        }
    }

}
