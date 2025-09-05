package com.inventory;

import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        UserDAO userDAO = new UserDAO();
        ProductDAO productDAO = new ProductDAO();
        SupplierDAO supplierDAO = new SupplierDAO();
        CustomerDAO customerDAO = new CustomerDAO();
        BillingDAO billingDAO = new BillingDAO();

        System.out.println("=== Inventory & Billing System ===");

        // Login
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (!userDAO.login(username, password)) {
            System.out.println("❌ Invalid login. Exiting...");
            return;
        }
        System.out.println("✅ Login success as " + username);

        // Main menu loop
        while (true) {
            System.out.println("\n--- Main Menu ---");
            // --- Main Menu ---
            System.out.println("1. View Products");
            System.out.println("2. Add Product");
            System.out.println("3. Update Product");
            System.out.println("4. Delete Product");
            System.out.println("5. View Customers");
            System.out.println("6. Add Customer");
            System.out.println("7. Update Customer");
            System.out.println("8. Delete Customer");
            System.out.println("9. View Suppliers");
            System.out.println("10. Create Bill");
            System.out.println("11. View Bills");
            System.out.println("0. Exit");


            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1: productDAO.listProducts(); break;
                case 2: addProduct(productDAO); break;
                case 3: updateProduct(productDAO); break;
                case 4: deleteProduct(productDAO); break;
                case 5: customerDAO.listCustomers(); break;
                case 6: addCustomer(customerDAO); break;
                case 7: updateCustomer(customerDAO); break;
                case 8: deleteCustomer(customerDAO); break;
                case 9: supplierDAO.listSuppliers(); break;
                case 10: createBill(billingDAO); break;
                case 11: billingDAO.listBills(); break;
                case 0:
                    System.out.println("👋 Exiting... Goodbye!");
                    return;
                default:
                    System.out.println("❌ Invalid choice, try again.");
            }


        }
    }

    private static void addProduct(ProductDAO productDAO) {
        System.out.print("Enter product name: ");
        String name = scanner.nextLine();
        System.out.print("Enter category: ");
        String category = scanner.nextLine();
        System.out.print("Enter price: ");
        double price = scanner.nextDouble();
        System.out.print("Enter stock quantity: ");
        int stock = scanner.nextInt();
        System.out.print("Enter supplier ID: ");
        int supplierId = scanner.nextInt();
        scanner.nextLine(); // consume newline

        productDAO.addProduct(name, category, price, stock, supplierId);
    }

    private static void addCustomer(CustomerDAO customerDAO) {
        System.out.print("Enter customer name: ");
        String name = scanner.nextLine();
        System.out.print("Enter phone: ");
        String phone = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        customerDAO.addCustomer(name, phone, email);
    }

    private static void createBill(BillingDAO billingDAO) {
        System.out.print("Enter customer ID: ");
        int customerId = scanner.nextInt();
        scanner.nextLine(); // consume newline
        billingDAO.createBill(customerId);
    }

    // --- Update Product ---
    private static void updateProduct(ProductDAO dao) {
        System.out.print("Enter product ID to update: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        System.out.print("New name: ");
        String name = scanner.nextLine();
        System.out.print("New category: ");
        String category = scanner.nextLine();
        System.out.print("New price: ");
        double price = scanner.nextDouble();
        System.out.print("New stock: ");
        int stock = scanner.nextInt();

        dao.updateProduct(id, name, category, price, stock);
    }

    // --- Delete Product ---
    private static void deleteProduct(ProductDAO dao) {
        System.out.print("Enter product ID to delete: ");
        int id = scanner.nextInt();
        dao.deleteProduct(id);
    }

    // --- Update Customer ---
    private static void updateCustomer(CustomerDAO dao) {
        System.out.print("Enter customer ID to update: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        System.out.print("New name: ");
        String name = scanner.nextLine();
        System.out.print("New phone: ");
        String phone = scanner.nextLine();
        System.out.print("New email: ");
        String email = scanner.nextLine();

        dao.updateCustomer(id, name, phone, email);
    }

    // --- Delete Customer ---
    private static void deleteCustomer(CustomerDAO dao) {
        System.out.print("Enter customer ID to delete: ");
        int id = scanner.nextInt();
        dao.deleteCustomer(id);
    }

}
