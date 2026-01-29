package Mini_project;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Employee {

    // 1️. Add New Employee
    void insertEmployee(Connection con, Scanner sc) throws SQLException {
    	System.out.print("Enter Employee ID: ");
        int emp_id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Employee Name: ");
        String emp_name = sc.nextLine();

        System.out.print("Enter Contact Number: ");
        long contact_no = sc.nextLong();
        sc.nextLine();

        System.out.print("Enter address: ");
        String address = sc.nextLine();
        System.out.print("enter your gender(M/F) :");
        String gender = sc.next();
        System.out.print("Enter Shift: ");
        String shift_time = sc.nextLine();

        System.out.print("Enter Salary: ");
        double salary = sc.nextDouble();

        try {
            CallableStatement cs = con.prepareCall("{CALL insert_employee_data(?, ?, ?, ?, ?,?, ?)}");
            cs.setInt(1, emp_id);
            cs.setString(2, emp_name);
            cs.setLong(3, contact_no);
            cs.setString(4, address);
            cs.setString(5, gender);
            cs.setString(6, shift_time);
            cs.setDouble(7, salary);

            boolean hasResult = cs.execute();

            if (hasResult) {
                ResultSet rs = cs.getResultSet();
                if (rs.next()) {
                    System.out.println(rs.getString("message"));
                }
                rs.close();
            }
            cs.close();
        }
        catch (SQLException e) {
            System.out.println("⚠ Error: " + e.getMessage());
        }
    }

    // 2️. Search Employee
    void searchEmployee(Connection con, Scanner sc) throws SQLException {
        System.out.println("Search Employee By:");
        System.out.println("1. Employee ID");
        System.out.println("2. Employee Name");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        String query = "";
        PreparedStatement ps = null;

        if (choice == 1) {
            System.out.print("Enter Employee ID: ");
            int emp_id = sc.nextInt();
            query = "SELECT * FROM employee WHERE emp_id = ?";
            ps = con.prepareStatement(query);
            ps.setInt(1, emp_id);
        } else if (choice == 2) {
            System.out.print("Enter Employee Name: ");
            String emp_name = sc.nextLine();
            query = "SELECT * FROM employee WHERE emp_name LIKE ?";
            ps = con.prepareStatement(query);
            ps.setString(1, "%" + emp_name + "%");
        } else {
            System.out.println("❌ Invalid choice!");
            return;
        }

        ResultSet rs = ps.executeQuery();
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println("\n--- Employee Details ---");
            System.out.println("ID       : " + rs.getInt("emp_id"));
            System.out.println("Name     : " + rs.getString("emp_name"));
            System.out.println("Contact  : " + rs.getLong("contact_no"));
            System.out.println("Position : " + rs.getString("position"));
            System.out.println("Shift    : " + rs.getString("shift"));
            System.out.println("Salary   : " + rs.getDouble("salary"));
        }

        if (!found)
            System.out.println("⚠ No employee found with given details.");

        rs.close();
        ps.close();
    }

    // 3️. Update Employee Details
    void updateEmployee(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Employee ID to update: ");
        int emp_id = sc.nextInt();
        sc.nextLine();

        // Check if exists
        String checkQuery = "SELECT emp_id FROM employee WHERE emp_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, emp_id);
        ResultSet rs = checkPs.executeQuery();

        if (!rs.next()) {
            System.out.println("⚠ Employee with ID " + emp_id + " not found!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        System.out.println("\nWhat do you want to update?");
        System.out.println("1. Contact Number");
        System.out.println("2. Position");
        System.out.println("3. Shift");
        System.out.println("4. Salary");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        String updateQuery = "";
        PreparedStatement ps = null;
        int rows = 0;

        switch (choice) {
            case 1:
                System.out.print("Enter new Contact Number: ");
                long newContact = sc.nextLong();
                updateQuery = "UPDATE employee SET contact_no = ? WHERE emp_id = ?";
                ps = con.prepareStatement(updateQuery);
                ps.setLong(1, newContact);
                ps.setInt(2, emp_id);
                rows = ps.executeUpdate();
                break;

            case 2:
                System.out.print("Enter new Position: ");
                String newPosition = sc.nextLine();
                updateQuery = "UPDATE employee SET position = ? WHERE emp_id = ?";
                ps = con.prepareStatement(updateQuery);
                ps.setString(1, newPosition);
                ps.setInt(2, emp_id);
                rows = ps.executeUpdate();
                break;

            case 3:
                System.out.print("Enter new Shift: ");
                String newShift = sc.nextLine();
                updateQuery = "UPDATE employee SET shift = ? WHERE emp_id = ?";
                ps = con.prepareStatement(updateQuery);
                ps.setString(1, newShift);
                ps.setInt(2, emp_id);
                rows = ps.executeUpdate();
                break;

            case 4:
                System.out.print("Enter new Salary: ");
                double newSalary = sc.nextDouble();
                updateQuery = "UPDATE employee SET salary = ? WHERE emp_id = ?";
                ps = con.prepareStatement(updateQuery);
                ps.setDouble(1, newSalary);
                ps.setInt(2, emp_id);
                rows = ps.executeUpdate();
                break;

            default:
                System.out.println("❌ Invalid choice!");
                return;
        }

        if (rows > 0)
            System.out.println("✅ Employee details updated successfully!");
        else
            System.out.println("⚠ Update failed!");

        ps.close();
    }

    // 4️.Delete Employee
    void deleteEmployee(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Employee ID to delete: ");
        int emp_id = sc.nextInt();
        sc.nextLine();

        String checkQuery = "SELECT emp_id FROM employee WHERE emp_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, emp_id);
        ResultSet rs = checkPs.executeQuery();

        if (!rs.next()) {
            System.out.println("⚠ Employee with ID " + emp_id + " not found!");
            rs.close();
            checkPs.close();
            return;
        }
        
        rs.close();
        checkPs.close();
        
        System.out.print("Are you sure you want to delete this employee? (Yes/No): ");
        String confirm = sc.next();
        if (confirm.equalsIgnoreCase("Yes")) {
            String deleteQuery = "DELETE FROM employee WHERE emp_id = ?";
            PreparedStatement ps = con.prepareStatement(deleteQuery);
            ps.setInt(1, emp_id);
            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println("✅ Employee deleted successfully!");
            else
                System.out.println("⚠ Failed to delete employee.");
            ps.close();
        } else {
            System.out.println("❎ Deletion cancelled.");
        }
        
    }
}
