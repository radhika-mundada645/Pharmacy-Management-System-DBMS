package Mini_project;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Scanner;

class MedicineCategory {

    // Add new category
    void addCategory(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Category ID: ");
        int category_id = sc.nextInt();
        sc.nextLine();

        // Check if already exists
        String checkQuery = "SELECT category_id FROM medicine_category WHERE category_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, category_id);
        ResultSet rs = checkPs.executeQuery();
        if (rs.next()) {
            System.out.println(" Category ID " + category_id + " already exists!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        System.out.print("Enter Category Name: ");
        String category_name = sc.nextLine();

        String insertQuery = "INSERT INTO medicine_category (category_id, category_name) VALUES (?, ?)";
        PreparedStatement ps = con.prepareStatement(insertQuery);
        ps.setInt(1, category_id);
        ps.setString(2, category_name);

        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("Category added successfully!");
        else
            System.out.println("Failed to add category.");

        ps.close();
    }

    // Update category name
    void updateCategory(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Category ID to update: ");
        int category_id = sc.nextInt();
        sc.nextLine();

        String checkQuery = "SELECT * FROM medicine_category WHERE category_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, category_id);
        ResultSet rs = checkPs.executeQuery();
        if (!rs.next()) {
            System.out.println("Category ID " + category_id + " not found!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        System.out.print("Enter new Category Name: ");
        String newName = sc.nextLine();

        String updateQuery = "UPDATE medicine_category SET category_name = ? WHERE category_id = ?";
        PreparedStatement ps = con.prepareStatement(updateQuery);
        ps.setString(1, newName);
        ps.setInt(2, category_id);

        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("Category updated successfully!");
        else
            System.out.println(" Failed to update category.");

        ps.close();
    }

    // Delete category
    void deleteCategory(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Category ID to delete: ");
        int category_id = sc.nextInt();
        sc.nextLine();

        // Check if exists
        String checkQuery = "SELECT * FROM medicine_category WHERE category_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, category_id);
        ResultSet rs = checkPs.executeQuery();
        if (!rs.next()) {
            System.out.println("Category not found!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        System.out.print("Are you sure you want to delete this category? (Yes/No): ");
        String confirm = sc.next();
        if (confirm.equalsIgnoreCase("Yes")) {
            String deleteQuery = "DELETE FROM medicine_category WHERE category_id = ?";
            PreparedStatement ps = con.prepareStatement(deleteQuery);
            ps.setInt(1, category_id);
            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println("Category deleted successfully!");
            else
                System.out.println("Deletion failed!");
            ps.close();
        } else {
            System.out.println(" Deletion cancelled.");
        }
    }

    // Search category
    void searchCategory(Connection con, Scanner sc) throws SQLException {
        System.out.println("Search Category By:");
        System.out.println("1. Category ID");
        System.out.println("2. Category Name");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        String query = "";
        PreparedStatement ps = null;

        if (choice == 1) {
            System.out.print("Enter Category ID: ");
            int id = sc.nextInt();
            query = "SELECT * FROM medicine_category WHERE category_id = ?";
            ps = con.prepareStatement(query);
            ps.setInt(1, id);
        } else if (choice == 2) {
            System.out.print("Enter Category Name: ");
            String name = sc.nextLine();
            query = "SELECT * FROM medicine_category WHERE category_name LIKE ?";
            ps = con.prepareStatement(query);
            ps.setString(1, "%" + name + "%");
        } else {
            System.out.println("Invalid choice!");
            return;
        }

        ResultSet rs = ps.executeQuery();
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println("\n--- Category Details ---");
            System.out.println("Category ID   : " + rs.getInt("category_id"));
            System.out.println("Category Name : " + rs.getString("category_name"));
        }
        if (!found)
            System.out.println("No matching category found!");
        rs.close();
        ps.close();
    }
    
    void countByCategory(Connection con, Scanner sc) {
        try {
            // Take category name input from user
            System.out.print("Enter Category Name: ");
            sc.nextLine(); // clear buffer if needed
            String catName = sc.nextLine();

            // Prepare the callable statement
            CallableStatement cs = con.prepareCall("{CALL countByCategory(?, ?)}");
            cs.setString(1, catName);
            // Register output parameter (total)
            cs.registerOutParameter(2, java.sql.Types.INTEGER);
            cs.execute();
            // Get the output value
            int totalMedicines = cs.getInt(2);
            System.out.println("\n===== Category Summary =====");
            System.out.println("Category: " + catName);
            System.out.println("Total Medicines: " + totalMedicines);

            cs.close();

        } 
        catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        }
    }
}
