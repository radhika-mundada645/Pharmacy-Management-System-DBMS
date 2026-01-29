package Mini_project;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Scanner;

import com.mysql.cj.jdbc.CallableStatement;

public class Stock {

    void addStock(Connection con, Scanner sc) throws SQLException {
    	System.out.print("Enter Medicine ID: ");
        int med_id = sc.nextInt();
        sc.nextLine();

        // Check if Medicine exists
        String medCheckQuery = "SELECT med_id FROM medicine WHERE med_id = ?";
        PreparedStatement medCheckPs = con.prepareStatement(medCheckQuery);
        medCheckPs.setInt(1, med_id);
        ResultSet medRs = medCheckPs.executeQuery();
        if (!medRs.next()) {
            System.out.println("Medicine ID " + med_id + " does not exist in medicine table!");
            medRs.close();
            medCheckPs.close();
            return;
        }
        medRs.close();
        medCheckPs.close();

        System.out.print("Enter Supplier ID: ");
        int supp_id = sc.nextInt();
        sc.nextLine();

        // Check if Supplier exists
        String suppCheckQuery = "SELECT supp_id FROM supplier WHERE supp_id = ?";
        PreparedStatement suppCheckPs = con.prepareStatement(suppCheckQuery);
        suppCheckPs.setInt(1, supp_id);
        ResultSet suppRs = suppCheckPs.executeQuery();
        if (!suppRs.next()) {
            System.out.println("Supplier ID " + supp_id + " does not exist in supplier table!");
            suppRs.close();
            suppCheckPs.close();
            return;
        }
        suppRs.close();
        suppCheckPs.close();

        System.out.print("Enter Quantity: ");
        int quantity = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Reorder Level: ");
        int reorder_level = sc.nextInt();
        sc.nextLine();

        // Current date for last_updated
        java.sql.Date today = new java.sql.Date(System.currentTimeMillis());

        // Check if stock already exists for this med_id and supp_id
        String checkQuery = "SELECT * FROM stock WHERE med_id = ? AND supp_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, med_id);
        checkPs.setInt(2, supp_id);
        ResultSet rs = checkPs.executeQuery();

        if (rs.next()) {
            // Record exists → update quantity and last_updated
            int existingQty = rs.getInt("quantity");
            int newQty = existingQty + quantity;

            String updateQuery = "UPDATE stock SET quantity = ?, reorder_level = ?, last_updated = ? WHERE med_id = ? AND supp_id = ?";
            PreparedStatement updatePs = con.prepareStatement(updateQuery);
            updatePs.setInt(1, newQty);
            updatePs.setInt(2, reorder_level);
            updatePs.setDate(3, today);
            updatePs.setInt(4, med_id);
            updatePs.setInt(5, supp_id);

            int rows = updatePs.executeUpdate();
            if (rows > 0)
                System.out.println("Stock updated successfully! New Quantity: " + newQty);
            else
                System.out.println("Failed to update stock.");

            updatePs.close();

        } 
        else {
            // Insert new record
            String insertQuery = "INSERT INTO stock (med_id, last_updated, quantity, reorder_level, supp_id) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement insertPs = con.prepareStatement(insertQuery);
            insertPs.setInt(1, med_id);
            insertPs.setDate(2, today);
            insertPs.setInt(3, quantity);
            insertPs.setInt(4, reorder_level);
            insertPs.setInt(5, supp_id);

            int rows = insertPs.executeUpdate();
            if (rows > 0)
                System.out.println("Stock added successfully!");
            else
                System.out.println("Failed to add stock.");

            insertPs.close();
        }

        rs.close();
        checkPs.close();
    }
    
    void deleteStock(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Medicine ID to delete: ");
        int med_id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Supplier ID to delete: ");
        int supp_id = sc.nextInt();
        sc.nextLine();

        // Check if the stock record exists
        String checkQuery = "SELECT * FROM stock WHERE med_id = ? AND supp_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, med_id);
        checkPs.setInt(2, supp_id);
        ResultSet rs = checkPs.executeQuery();

        if (!rs.next()) {
            System.out.println("Stock record with Medicine ID " + med_id + " and Supplier ID " + supp_id + " not found!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        // Confirm deletion
        System.out.print("Are you sure you want to delete this stock record? (Yes/No): ");
        String confirm = sc.next();

        if (confirm.compareTo("Yes") == 0){
            String deleteQuery = "DELETE FROM stock WHERE med_id = ? AND supp_id = ?";
            PreparedStatement ps = con.prepareStatement(deleteQuery);
            ps.setInt(1, med_id);
            ps.setInt(2, supp_id);

            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println("Stock record deleted successfully!");
            else
                System.out.println("Failed to delete stock record.");

            ps.close();
        } 
        else {
            System.out.println("Deletion cancelled.");
        }
    }
    void get_stock_status(Connection con,Scanner sc) {
        java.sql.CallableStatement cs = null;

        try {
            
            // Step 3: Take user input
            System.out.print("Enter Quantity: ");
            int qty = sc.nextInt();
            System.out.print("Enter Reorder Level: ");
            int reorderLevel = sc.nextInt();

            // Step 4: Prepare CallableStatement to call MySQL function
            // Use '? = call function_name(?, ?)' for return + params
            String sql = "{? = CALL get_stock_status(?, ?)}";
            cs = con.prepareCall(sql);

            // Step 5: Register return type and input parameters
            cs.registerOutParameter(1, Types.VARCHAR); // return value
            cs.setInt(2, qty);                         // first argument
            cs.setInt(3, reorderLevel);                // second argument

            // Step 6: Execute
            cs.execute();

            // Step 7: Retrieve and display result
            String status = cs.getString(1);
            System.out.println("Stock Status: " + status);

        } catch (Exception e) {
            e.printStackTrace();
        } 
        }
    void showFullStockDetails(Connection con) {
        String query = """
            SELECT m.med_id, m.med_name, mc.category_name, s.quantity, s.reorder_level, 
                   sp.supp_name, s.last_updated
            FROM stock s
            JOIN medicine m ON s.med_id = m.med_id
            JOIN medicine_category mc ON m.category_id = mc.category_id
            JOIN supplier sp ON s.supp_id = sp.supp_id
            ORDER BY m.med_name;
        """;

        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("📦 Complete Stock Details:");
            System.out.println("--------------------------------------------------------------------------");
            System.out.printf("%-8s %-20s %-15s %-10s %-12s %-18s %-12s%n",
                    "ID", "Medicine", "Category", "Qty", "Reorder", "Supplier", "Updated");
            System.out.println("--------------------------------------------------------------------------");

            while (rs.next()) {
                System.out.printf("%-8d %-20s %-15s %-10d %-12d %-18s %-12s%n",
                        rs.getInt("med_id"),
                        rs.getString("med_name"),
                        rs.getString("category_name"),
                        rs.getInt("quantity"),
                        rs.getInt("reorder_level"),
                        rs.getString("supp_name"),
                        rs.getDate("last_updated"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
