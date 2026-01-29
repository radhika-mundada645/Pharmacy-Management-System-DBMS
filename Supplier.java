package Mini_project;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

class Supplier {

    void insertNewSupplier(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Supplier ID: ");
        int supp_id = sc.nextInt();
        sc.nextLine(); // consume newline

        System.out.print("Enter Supplier Name: ");
        String supp_name = sc.nextLine();

        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        System.out.print("Enter City: ");
        String city = sc.nextLine();

        // SQL query
        String query = "INSERT INTO supplier (supp_id, supp_name, phone, email, city) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, supp_id);
        ps.setString(2, supp_name);
        ps.setString(3, phone);
        ps.setString(4, email);
        ps.setString(5, city);

        int rows = ps.executeUpdate();

        if (rows > 0)
            System.out.println("Supplier inserted successfully!");
        else
            System.out.println("Failed to insert supplier.");

        ps.close();
    }

    void searchSupplier(Connection con, Scanner sc) throws SQLException {
        System.out.println("Search Supplier By:");
        System.out.println("1. Supplier ID");
        System.out.println("2. Supplier Name");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine(); // consume newline

        String query = "";
        PreparedStatement ps = null;

        if (choice == 1) {
            System.out.print("Enter Supplier ID to search: ");
            int supp_id = sc.nextInt();
            query = "SELECT * FROM supplier WHERE supp_id = ?";
            ps = con.prepareStatement(query);
            ps.setInt(1, supp_id);

        } 
        else if (choice == 2) {
            System.out.print("Enter Supplier Name to search: ");
            String supp_name = sc.nextLine();
            query = "SELECT * FROM supplier WHERE supp_name LIKE ?";
            ps = con.prepareStatement(query);
            ps.setString(1, "%" + supp_name + "%");

        } 
        else {
            System.out.println("Invalid choice!");
            return;
        }

        ResultSet rs = ps.executeQuery();
        boolean found = false;

        while (rs.next()) {
            found = true;
            System.out.println("\n--- Supplier Details ---");
            System.out.println("Supplier ID   : " + rs.getInt("supp_id"));
            System.out.println("Name          : " + rs.getString("supp_name"));
            System.out.println("Phone         : " + rs.getString("phone"));
            System.out.println("Email         : " + rs.getString("email"));
            System.out.println("City          : " + rs.getString("city"));
        }

        if (!found)
            System.out.println("No supplier found with the given details!");

        rs.close();
        ps.close();
    }
    
    void updateSupplier(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Supplier ID to update: ");
        int supp_id = sc.nextInt();
        sc.nextLine();

        // Check if supplier exists
        String checkQuery = "SELECT supp_id FROM supplier WHERE supp_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, supp_id);
        ResultSet rs = checkPs.executeQuery();

        if (!rs.next()) {
            System.out.println("Supplier with ID " + supp_id + " not found!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        // Menu to choose which field to update
        System.out.println("\nWhat do you want to update?");
        System.out.println("1. Phone");
        System.out.println("2. City");
        System.out.println("3. Email");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine(); // consume newline

        String updateQuery = "";
        PreparedStatement ps = null;
        int rows = 0;

        switch (choice) {
            case 1:
                System.out.print("Enter new Phone: ");
                String newPhone = sc.nextLine();
                updateQuery = "UPDATE supplier SET phone = ? WHERE supp_id = ?";
                ps = con.prepareStatement(updateQuery);
                ps.setString(1, newPhone);
                ps.setInt(2, supp_id);
                rows = ps.executeUpdate();
                break;

            case 2:
                System.out.print("Enter new City: ");
                String newCity = sc.nextLine();
                updateQuery = "UPDATE supplier SET city = ? WHERE supp_id = ?";
                ps = con.prepareStatement(updateQuery);
                ps.setString(1, newCity);
                ps.setInt(2, supp_id);
                rows = ps.executeUpdate();
                break;

            case 3:
                System.out.print("Enter new Email: ");
                String newEmail = sc.nextLine();
                updateQuery = "UPDATE supplier SET email = ? WHERE supp_id = ?";
                ps = con.prepareStatement(updateQuery);
                ps.setString(1, newEmail);
                ps.setInt(2, supp_id);
                rows = ps.executeUpdate();
                break;

            default:
                System.out.println("Invalid choice!");
                return;
        }

        if (rows > 0)
            System.out.println("Supplier details updated successfully!");
        else
            System.out.println("Update failed!");

        ps.close();
    }
    
    void deleteSupplier(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Supplier ID to delete: ");
        int supp_id = sc.nextInt();
        sc.nextLine(); // consume newline

        // Check if supplier exists
        String checkQuery = "SELECT supp_id FROM supplier WHERE supp_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, supp_id);
        ResultSet rs = checkPs.executeQuery();

        if (!rs.next()) {
            System.out.println("Supplier with ID " + supp_id + " not found!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        // Confirm deletion
        System.out.print("Are you sure you want to delete this supplier? (Yes/No): ");
        String confirm = sc.next();

        if (confirm.equalsIgnoreCase("Yes")) {
            String deleteQuery = "DELETE FROM supplier WHERE supp_id = ?";
            PreparedStatement ps = con.prepareStatement(deleteQuery);
            ps.setInt(1, supp_id);

            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println("Supplier deleted successfully!");
            else
                System.out.println("Failed to delete supplier.");

            ps.close();
        } 
        else {
            System.out.println("Deletion cancelled.");
        }
    }
}