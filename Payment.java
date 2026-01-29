package Mini_project;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

class Payment {

    void insertNewPayment(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Payment ID: ");
        int payment_id = sc.nextInt();

        System.out.print("Enter Sales ID: ");
        int sales_id = sc.nextInt();

        System.out.print("Enter Amount: ");
        double amt = sc.nextDouble();
        sc.nextLine(); // consume newline

        System.out.print("Enter Payment Mode (Cash/Card/UPI): ");
        String mode = sc.nextLine();

        // Auto-set payment status based on mode
        String status;
        if (mode.equalsIgnoreCase("Cash") || mode.equalsIgnoreCase("UPI")) {
            status = "Paid";
        } 
        else if (mode.equalsIgnoreCase("Card")) {
            status = "Pending";
        } 
        else {
            status = "Pending"; // default fallback
        }

        java.sql.Date pay_date = new java.sql.Date(System.currentTimeMillis());

        // Check if sales_id exists
        PreparedStatement checkSale = con.prepareStatement("SELECT sales_id FROM sales WHERE sales_id = ?");
        checkSale.setInt(1, sales_id);
        ResultSet rs = checkSale.executeQuery();
        if (!rs.next()) {
            System.out.println("Invalid Sales ID!");
            rs.close();
            checkSale.close();
            return;
        }
        rs.close();
        checkSale.close();

        // Insert payment record
        String query = "INSERT INTO payment (payment_id, sales_id, pay_date, amt, mode, status) VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, payment_id);
        ps.setInt(2, sales_id);
        ps.setDate(3, pay_date);
        ps.setDouble(4, amt);
        ps.setString(5, mode);
        ps.setString(6, status);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Payment recorded successfully!");
            System.out.println("Payment Status: " + status);
        } else {
            System.out.println("Failed to insert payment record!");
        }

        ps.close();
    }

    void viewPaymentBySalesId(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Sales ID to view payments: ");
        int sales_id = sc.nextInt();

        String query = "SELECT * FROM payment WHERE sales_id = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, sales_id);
        ResultSet rs = ps.executeQuery();

        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println("\n--- Payment Details ---");
            System.out.println("Payment ID : " + rs.getInt("payment_id"));
            System.out.println("Sales ID   : " + rs.getInt("sales_id"));
            System.out.println("Date       : " + rs.getDate("pay_date"));
            System.out.println("Amount     : " + rs.getDouble("amt"));
            System.out.println("Mode       : " + rs.getString("mode"));
            System.out.println("Status     : " + rs.getString("status"));
        }

        if (!found) {
            System.out.println("No payment found for this Sales ID.");
        }

        rs.close();
        ps.close();
    }
}
