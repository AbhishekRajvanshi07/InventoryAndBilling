package com.inventory;

import java.sql.*;
import java.util.Scanner;

public class BillingDAO {
    private final Scanner scanner = new Scanner(System.in);

    public void createBill(int customerId) {
        String insertBillSQL = "INSERT INTO bills (customer_id, total_amount) VALUES (?, ?)";
        String insertItemSQL = "INSERT INTO bill_items (bill_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        String updateStockSQL = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ?";
        double total = 0.0;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // transaction

            // Step 1: Insert empty bill with total = 0
            PreparedStatement billStmt = conn.prepareStatement(insertBillSQL, Statement.RETURN_GENERATED_KEYS);
            billStmt.setInt(1, customerId);
            billStmt.setDouble(2, 0.0);
            billStmt.executeUpdate();

            ResultSet rs = billStmt.getGeneratedKeys();
            rs.next();
            int billId = rs.getInt(1);

            // Step 2: Add items
            while (true) {
                System.out.print("Enter product ID (0 to finish): ");
                int productId = scanner.nextInt();
                if (productId == 0) break;

                System.out.print("Enter quantity: ");
                int qty = scanner.nextInt();

                // Fetch price
                PreparedStatement priceStmt = conn.prepareStatement("SELECT price FROM products WHERE product_id = ?");
                priceStmt.setInt(1, productId);
                ResultSet pr = priceStmt.executeQuery();
                if (pr.next()) {
                    double price = pr.getDouble("price");
                    double lineTotal = price * qty;
                    total += lineTotal;

                    // Insert into bill_items
                    PreparedStatement itemStmt = conn.prepareStatement(insertItemSQL);
                    itemStmt.setInt(1, billId);
                    itemStmt.setInt(2, productId);
                    itemStmt.setInt(3, qty);
                    itemStmt.setDouble(4, price);
                    itemStmt.executeUpdate();

                    // Update stock
                    PreparedStatement stockStmt = conn.prepareStatement(updateStockSQL);
                    stockStmt.setInt(1, qty);
                    stockStmt.setInt(2, productId);
                    stockStmt.executeUpdate();

                    System.out.println("✅ Added item: Product " + productId + " | Qty " + qty + " | Line Total = " + lineTotal);
                } else {
                    System.out.println("❌ Invalid product ID");
                }
            }

            // Step 3: Update total in bills table
            PreparedStatement updateBill = conn.prepareStatement("UPDATE bills SET total_amount = ? WHERE bill_id = ?");
            updateBill.setDouble(1, total);
            updateBill.setInt(2, billId);
            updateBill.executeUpdate();

            conn.commit();
            System.out.println("✅ Bill created with ID: " + billId + " | Total = " + total);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 🔹 View all bills with items
    public void listBills() {
        String sqlBills = "SELECT b.bill_id, c.name AS customer, b.date, b.total_amount " +
                "FROM bills b LEFT JOIN customers c ON b.customer_id = c.customer_id ORDER BY b.bill_id";

        String sqlItems = "SELECT bi.bill_item_id, bi.product_id, p.name, bi.quantity, bi.price " +
                "FROM bill_items bi JOIN products p ON bi.product_id = p.product_id WHERE bi.bill_id = ?";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlBills)) {

            System.out.println("\n🧾 Bills:");
            while (rs.next()) {
                int billId = rs.getInt("bill_id");
                String customer = rs.getString("customer");
                String date = rs.getString("date");
                double total = rs.getDouble("total_amount");

                System.out.printf("\nBill ID: %d | Customer: %s | Date: %s | Total: %.2f\n",
                        billId, customer, date, total);

                // fetch bill items
                PreparedStatement itemStmt = conn.prepareStatement(sqlItems);
                itemStmt.setInt(1, billId);
                ResultSet items = itemStmt.executeQuery();
                while (items.next()) {
                    int productId = items.getInt("product_id");
                    String productName = items.getString("name");
                    int qty = items.getInt("quantity");
                    double price = items.getDouble("price");

                    System.out.printf("   - Item: %s (ID %d) | Qty: %d | Price: %.2f | Line Total: %.2f\n",
                            productName, productId, qty, price, (price * qty));
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Error fetching bills: " + e.getMessage());
        }
    }

}
