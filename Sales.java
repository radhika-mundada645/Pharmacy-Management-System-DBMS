package Mini_project;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Sales {

    // Helper method to check if record exists in a table
    boolean recordExists(Connection con, String table, String column, int id) throws SQLException {
        String query = "SELECT 1 FROM " + table + " WHERE " + column + " = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        boolean exists = rs.next();
        rs.close();
        ps.close();
        return exists;
    }
    //highest selling medicine
    void highestSellingMedicine(Connection con) throws SQLException {
        String query = """
            SELECT m.med_name, SUM(s.quantity) AS total_sold
            FROM sales s
            JOIN medicine m ON s.med_id = m.med_id
            GROUP BY m.med_name
            ORDER BY total_sold DESC
            LIMIT 1;
        """;

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(query);

        if (rs.next()) {
            System.out.println("Best Selling Medicine: " + rs.getString("med_name"));
            System.out.println("Total Units Sold: " + rs.getInt("total_sold"));
        } else {
            System.out.println("No sales data found.");
        }

        rs.close();
        st.close();
    }
    void showMedicinesSoldByEmployee(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Employee ID: ");
        int empId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Date (YYYY-MM-DD): ");
        String salesDate = sc.nextLine();

        String query = """
            SELECT e.emp_name, m.med_name, s.quantity, s.sales_date
            FROM sales s
            JOIN employee e ON s.emp_id = e.emp_id
            JOIN medicine m ON s.med_id = m.med_id
            WHERE e.emp_id = ? AND s.sales_date = ?
        """;

        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, empId);
        ps.setString(2, salesDate);

        ResultSet rs = ps.executeQuery();
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.printf("Employee: %s | Medicine: %s | Quantity: %d | Date: %s%n",
                rs.getString("emp_name"),
                rs.getString("med_name"),
                rs.getInt("quantity"),
                rs.getDate("sales_date"));
        }
        if (!found) System.out.println("⚠️ No sales found for the given employee on this date.");

        rs.close();
        ps.close();
    }

    void showDailySalesSummary(Connection con, Scanner sc) {
        try {
            // Take date input from user
            System.out.print("Enter the date (YYYY-MM-DD): ");
            String dateInput = sc.next(); // Example: 2025-11-04

            // Prepare callable statement for stored procedure
            CallableStatement cs = con.prepareCall("{CALL daily_sales_summary(?)}");
            cs.setDate(1, Date.valueOf(dateInput));  // Convert String → java.sql.Date

            // Execute the procedure
            boolean hasResult = cs.execute();

            // Process ResultSet
            if (hasResult) {
                ResultSet rs = cs.getResultSet();
                if (rs.next()) {
                    System.out.println("\n===== Daily Sales Summary =====");
                    System.out.println("Total Sales: " + rs.getDouble("Total Sales"));
                    System.out.println("Total Items Sold: " + rs.getInt("Total Items Sold"));
                    System.out.println("Top Medicine: " + rs.getString("Top Medicine"));
                } else {
                    System.out.println("⚠ No sales data found for that date.");
                }
                rs.close();
            }

            cs.close();
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("⚠ Invalid date format! Please use YYYY-MM-DD.");
        }
    }
    void insertNewSale(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Sales ID: ");
        int sales_id = sc.nextInt();
        System.out.print("Enter Customer ID: ");
        int cust_id = sc.nextInt();
        System.out.print("Enter Employee ID: ");
        int emp_id = sc.nextInt();
        System.out.print("Enter Medicine ID: ");
        int med_id = sc.nextInt();
        System.out.print("Enter Quantity: ");
        int quantity = sc.nextInt();
        System.out.print("Enter Total Amount: ");
        double total_amt = sc.nextDouble();
        sc.nextLine();
        System.out.print("Enter Payment Mode (Cash/Card/UPI): ");
        String pay_mode = sc.nextLine();

        // Check if IDs exist before insertion
        if (!recordExists(con, "customer", "cust_id", cust_id)) {
            System.out.println("Customer ID " + cust_id + " not found in 'customer' table.");
            return;
        }
        if (!recordExists(con, "employee", "emp_id", emp_id)) {
            System.out.println("Employee ID " + emp_id + " not found in 'employee' table.");
            return;
        }
        if (!recordExists(con, "medicine", "med_id", med_id)) {
            System.out.println("Medicine ID " + med_id + " not found in 'medicine' table.");
            return;
        }

        java.sql.Date sales_date = new java.sql.Date(System.currentTimeMillis());

        String query = "INSERT INTO sales (sales_id, cust_id, emp_id, med_id, quantity, total_amt, sales_date, pay_mode) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, sales_id);
        ps.setInt(2, cust_id);
        ps.setInt(3, emp_id);
        ps.setInt(4, med_id);
        ps.setInt(5, quantity);
        ps.setDouble(6, total_amt);
        ps.setDate(7, sales_date);
        ps.setString(8, pay_mode);

        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("Sale record inserted successfully!");
        else
            System.out.println("Failed to insert sale record.");

        ps.close();
    }

    void searchSale(Connection con, Scanner sc) throws SQLException {
        System.out.println("Search Sale By:");
        System.out.println("1. Sales ID");
        System.out.println("2. Customer ID");
        System.out.print("Enter choice: ");
        int choice = sc.nextInt();

        String query = "";
        PreparedStatement ps;

        if (choice == 1) {
            System.out.print("Enter Sales ID: ");
            int sales_id = sc.nextInt();
            query = "SELECT * FROM sales WHERE sales_id = ?";
            ps = con.prepareStatement(query);
            ps.setInt(1, sales_id);
        } else if (choice == 2) {
            System.out.print("Enter Customer ID: ");
            int cust_id = sc.nextInt();
            query = "SELECT * FROM sales WHERE cust_id = ?";
            ps = con.prepareStatement(query);
            ps.setInt(1, cust_id);
        } else {
            System.out.println("Invalid choice!");
            return;
        }

        ResultSet rs = ps.executeQuery();
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println("\n--- Sale Details ---");
            System.out.println("Sales ID   : " + rs.getInt("sales_id"));
            System.out.println("Customer ID: " + rs.getInt("cust_id"));
            System.out.println("Employee ID: " + rs.getInt("emp_id"));
            System.out.println("Medicine ID: " + rs.getInt("med_id"));
            System.out.println("Quantity   : " + rs.getInt("quantity"));
            System.out.println("Total Amt  : " + rs.getDouble("total_amt"));
            System.out.println("Sales Date : " + rs.getDate("sales_date"));
            System.out.println("Pay Mode   : " + rs.getString("pay_mode"));
        }

        if (!found)
            System.out.println("No sale record found.");

        rs.close();
        ps.close();
    }

    void updateSale(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Sales ID to update: ");
        int sales_id = sc.nextInt();

        String checkQuery = "SELECT * FROM sales WHERE sales_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, sales_id);
        ResultSet rs = checkPs.executeQuery();

        if (!rs.next()) {
            System.out.println("No record found!");
            rs.close();
            checkPs.close();
            return;
        }

        rs.close();
        checkPs.close();

        System.out.println("\nWhat do you want to update?");
        System.out.println("1. Quantity");
        System.out.println("2. Total Amount");
        System.out.println("3. Payment Mode");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        String updateQuery = "";
        PreparedStatement ps;
        int rows = 0;

        switch (choice) {
            case 1:
                System.out.print("Enter new Quantity: ");
                int newQty = sc.nextInt();
                updateQuery = "UPDATE sales SET quantity = ? WHERE sales_id = ?";
                ps = con.prepareStatement(updateQuery);
                ps.setInt(1, newQty);
                ps.setInt(2, sales_id);
                rows = ps.executeUpdate();
                break;
            case 2:
                System.out.print("Enter new Total Amount: ");
                double newAmt = sc.nextDouble();
                updateQuery = "UPDATE sales SET total_amt = ? WHERE sales_id = ?";
                ps = con.prepareStatement(updateQuery);
                ps.setDouble(1, newAmt);
                ps.setInt(2, sales_id);
                rows = ps.executeUpdate();
                break;
            case 3:
                System.out.print("Enter new Payment Mode: ");
                String newMode = sc.nextLine();
                updateQuery = "UPDATE sales SET pay_mode = ? WHERE sales_id = ?";
                ps = con.prepareStatement(updateQuery);
                ps.setString(1, newMode);
                ps.setInt(2, sales_id);
                rows = ps.executeUpdate();
                break;
            default:
                System.out.println("Invalid choice!");
                return;
        }

        if (rows > 0)
            System.out.println("Sale updated successfully!");
        else
            System.out.println("Update failed!");

        ps.close();
    }

    void deleteSale(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Sales ID to delete: ");
        int sales_id = sc.nextInt();
        sc.nextLine();

        String checkQuery = "SELECT * FROM sales WHERE sales_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, sales_id);
        ResultSet rs = checkPs.executeQuery();

        if (!rs.next()) {
            System.out.println("No record found!");
            rs.close();
            checkPs.close();
            return;
        }

        rs.close();
        checkPs.close();

        System.out.print("Are you sure you want to delete this sale record? (Yes/No): ");
        String confirm = sc.nextLine();
        if (confirm.equalsIgnoreCase("Yes")) {
            String deleteQuery = "DELETE FROM sales WHERE sales_id = ?";
            PreparedStatement ps = con.prepareStatement(deleteQuery);
            ps.setInt(1, sales_id);
            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println("Sale deleted successfully!");
            else
                System.out.println("Deletion failed!");
            ps.close();
        } 
        else {
            System.out.println("Deletion cancelled.");
        }
    }
}

