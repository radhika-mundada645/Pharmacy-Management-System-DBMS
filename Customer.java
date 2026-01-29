package Mini_project;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

class Customer{	
	void insertNewCustomer(Connection con,Scanner sc) throws SQLException {
		System.out.print("Enter Customer ID: ");
        int cust_id = sc.nextInt();
        sc.nextLine(); 
        System.out.print("Enter Customer Name: ");
        String cust_name = sc.nextLine();
        System.out.print("Enter Gender (M/F): ");
        char gender = sc.next().charAt(0);
        System.out.print("Enter DOB(yyyy-mm-dd): ");
        String dobInput = sc.next();
        java.sql.Date dob = java.sql.Date.valueOf(dobInput);
        System.out.print("Enter Contact Number: ");
        long contact_no = sc.nextLong();
        sc.nextLine(); 
        System.out.print("Enter Address: ");
        String address = sc.nextLine();
        System.out.print("Enter Email ID: ");
        String email = sc.nextLine();

        // 3️ Prepare SQL query
        try {
        String query = "INSERT INTO customer (cust_id, cust_name, gender, dob, contact_no, address, email) VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, cust_id);
        ps.setString(2, cust_name);
        ps.setString(3, String.valueOf(gender));
        ps.setDate(4, dob);
        ps.setLong(5, contact_no);
        ps.setString(6, address);
        ps.setString(7, email);

        // 4️ Execute query
        int rows = ps.executeUpdate();
        
        // 5️ Show result
        if (rows > 0) {
        	System.out.println("Customer inserted successfully!");
        }
        else {
        	System.out.println("Failed to insert customer.");
        }
		ps.close();
	}catch(SQLException e) {
	System.out.println(e.getMessage());
	}
        
        }
	
	void searchCustomer(Connection con, Scanner sc) throws SQLException {
        System.out.println("Search Customer By:");
        System.out.println("1. Customer ID");
        System.out.println("2. Customer Name");
        System.out.print("Enter choice: ");
        int choice = sc.nextInt();
        sc.nextLine(); 

        String query = "";
        PreparedStatement ps = null;

        // Case 1: Search by ID
        if (choice == 1) {
            System.out.print("Enter Customer ID to search: ");
            int cust_id = sc.nextInt();
            query = "SELECT * FROM customer WHERE cust_id = ?";
            ps = con.prepareStatement(query);
            ps.setInt(1, cust_id);
        }
        // Case 2: Search by Name
        else if (choice == 2) {
            System.out.print("Enter Customer Name to search: ");
            String cust_name = sc.nextLine();
            query = "SELECT * FROM customer WHERE cust_name LIKE ?";
            ps = con.prepareStatement(query);
            ps.setString(1, "%" + cust_name + "%");
        } 
        else {
            System.out.println("Invalid choice!");
            return;
        }

        // Execute query
        ResultSet rs = ps.executeQuery();

        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println("\n--- Customer Details ---");
            System.out.println("Customer ID   : " + rs.getInt("cust_id"));
            System.out.println("Name          : " + rs.getString("cust_name"));
            System.out.println("Gender        : " + rs.getString("gender"));
            System.out.println("Contact No.   : " + rs.getLong("contact_no"));
            System.out.println("Address       : " + rs.getString("address"));
            System.out.println("Email ID      : " + rs.getString("email"));
        }

        if (!found) {
            System.out.println("No customer found with the given details!");
        }

        rs.close();
        ps.close();
    }
	
	void updateCustomer(Connection con, Scanner sc) throws SQLException {
	    System.out.print("Enter Customer ID to update: ");
	    int cust_id = sc.nextInt();
	    sc.nextLine();

	    // Check if customer exists
	    String checkQuery = "SELECT cust_id FROM customer WHERE cust_id = ?";
	    PreparedStatement checkPs = con.prepareStatement(checkQuery);
	    checkPs.setInt(1, cust_id);
	    ResultSet rs = checkPs.executeQuery();

	    if (!rs.next()) {
	        System.out.println("Customer with ID " + cust_id + " not found!");
	        rs.close();
	        checkPs.close();
	        return;
	    }
	    rs.close();
	    checkPs.close();

	    // Menu for updating specific fields
	    System.out.println("\nWhat do you want to update?");
	    System.out.println("1. Address");
	    System.out.println("2. Contact Number");
	    System.out.println("3. Email ID");
	    System.out.print("Enter your choice: ");
	    int choice = sc.nextInt();
	    sc.nextLine(); // consume newline

	    String updateQuery = "";
	    PreparedStatement ps = null;
	    int rows = 0;

	    switch (choice) {
	        case 1:
	            System.out.print("Enter new Address: ");
	            String newAddress = sc.nextLine();
	            updateQuery = "UPDATE customer SET address = ? WHERE cust_id = ?";
	            ps = con.prepareStatement(updateQuery);
	            ps.setString(1, newAddress);
	            ps.setInt(2, cust_id);
	            rows = ps.executeUpdate();
	            break;

	        case 2:
	            System.out.print("Enter new Contact Number: ");
	            long newContact = sc.nextLong();
	            updateQuery = "UPDATE customer SET contact_no = ? WHERE cust_id = ?";
	            ps = con.prepareStatement(updateQuery);
	            ps.setLong(1, newContact);
	            ps.setInt(2, cust_id);
	            rows = ps.executeUpdate();
	            break;

	        case 3:
	            System.out.print("Enter new Email ID: ");
	            String newEmail = sc.nextLine();
	            updateQuery = "UPDATE customer SET email = ? WHERE cust_id = ?";
	            ps = con.prepareStatement(updateQuery);
	            ps.setString(1, newEmail);
	            ps.setInt(2, cust_id);
	            rows = ps.executeUpdate();
	            break;

	        default:
	            System.out.println("Invalid choice!");
	            return;
	    }

	    if (rows > 0)
	        System.out.println("Customer details updated successfully!");
	    else
	        System.out.println("Update failed!");

	    ps.close();
	}
	
	void deleteCustomer(Connection con, Scanner sc) throws SQLException {
	    System.out.print("Enter Customer ID to delete: ");
	    int cust_id = sc.nextInt();
	    sc.nextLine();

	    // Check if the customer exists
	    String checkQuery = "SELECT cust_id FROM customer WHERE cust_id = ?";
	    PreparedStatement checkPs = con.prepareStatement(checkQuery);
	    checkPs.setInt(1, cust_id);
	    ResultSet rs = checkPs.executeQuery();

	    if (!rs.next()) {
	        System.out.println("Customer with ID " + cust_id + " not found!");
	        rs.close();
	        checkPs.close();
	        return;
	    }
	    rs.close();
	    checkPs.close();

	    // Confirm before deleting
	    System.out.print("Are you sure you want to delete this customer? (Yes/No): ");
	    String confirm = sc.next();

	    if (confirm.equalsIgnoreCase("Yes")) {
	        String deleteQuery = "DELETE FROM customer WHERE cust_id = ?";
	        PreparedStatement ps = con.prepareStatement(deleteQuery);
	        ps.setInt(1, cust_id);

	        int rows = ps.executeUpdate();
	        if (rows > 0)
	            System.out.println("Customer deleted successfully!");
	        else
	            System.out.println("Failed to delete customer.");

	        ps.close();
	    } 
	    else {
	        System.out.println("Deletion cancelled.");
	    }
	}
}