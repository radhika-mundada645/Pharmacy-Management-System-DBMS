package Mini_project;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Medicine {

    // Add new medicine
    void addMedicine(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Medicine ID: ");
        int med_id = sc.nextInt();
        sc.nextLine();

        // Check if medicine already exists
        String checkQuery = "SELECT med_id FROM medicine WHERE med_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, med_id);
        ResultSet rs = checkPs.executeQuery();
        if (rs.next()) {
            System.out.println("Medicine ID " + med_id + " already exists!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        System.out.print("Enter Medicine Name: ");
        String med_name = sc.nextLine();
        System.out.print("Enter Brand: ");
        String brand = sc.nextLine();
        System.out.print("Enter Price: ");
        double price = sc.nextDouble();
        System.out.print("Enter Manufacturing Date (yyyy-mm-dd): ");
        String mfgInput = sc.next();
        java.sql.Date mfg_date = java.sql.Date.valueOf(mfgInput);
        System.out.print("Enter Expiry Date (yyyy-mm-dd): ");
        String expInput = sc.next();
        java.sql.Date exp_date = java.sql.Date.valueOf(expInput);
        System.out.print("Enter Category ID: ");
        int category_id = sc.nextInt();

        // Check if category exists
        String catCheck = "SELECT category_id FROM medicine_category WHERE category_id = ?";
        PreparedStatement catPs = con.prepareStatement(catCheck);
        catPs.setInt(1, category_id);
        ResultSet catRs = catPs.executeQuery();
        if (!catRs.next()) {
            System.out.println(" Category ID " + category_id + " does not exist!");
            catRs.close();
            catPs.close();
            return;
        }
        catRs.close();
        catPs.close();

        String insertQuery = "INSERT INTO medicine (med_id, med_name, brand, price, mfg_date, exp_date, category_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(insertQuery);
        ps.setInt(1, med_id);
        ps.setString(2, med_name);
        ps.setString(3, brand);
        ps.setDouble(4, price);
        ps.setDate(5, mfg_date);
        ps.setDate(6, exp_date);
        ps.setInt(7, category_id);

        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println(" Medicine added successfully!");
        else
            System.out.println(" Failed to add medicine.");
        ps.close();
    }

    // Update medicine details
    void updateMedicine(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Medicine ID to update: ");
        int med_id = sc.nextInt();
        sc.nextLine();

        String checkQuery = "SELECT * FROM medicine WHERE med_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, med_id);
        ResultSet rs = checkPs.executeQuery();
        if (!rs.next()) {
            System.out.println(" Medicine ID " + med_id + " not found!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        System.out.println("\nWhat do you want to update?");
        System.out.println("1. Price");
        System.out.println("2. Expiry Date");
        System.out.println("3. Brand");
        System.out.println("4. Category ID");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        String query = "";
        PreparedStatement ps = null;
        int rows = 0;

        switch (choice) {
            case 1:
                System.out.print("Enter new Price: ");
                double newPrice = sc.nextDouble();
                query = "UPDATE medicine SET price = ? WHERE med_id = ?";
                ps = con.prepareStatement(query);
                ps.setDouble(1, newPrice);
                ps.setInt(2, med_id);
                break;

            case 2:
                System.out.print("Enter new Expiry Date (yyyy-mm-dd): ");
                String expInput = sc.next();
                java.sql.Date newExpDate = java.sql.Date.valueOf(expInput);
                query = "UPDATE medicine SET exp_date = ? WHERE med_id = ?";
                ps = con.prepareStatement(query);
                ps.setDate(1, newExpDate);
                ps.setInt(2, med_id);
                break;

            case 3:
                System.out.print("Enter new Brand: ");
                String newBrand = sc.nextLine();
                query = "UPDATE medicine SET brand = ? WHERE med_id = ?";
                ps = con.prepareStatement(query);
                ps.setString(1, newBrand);
                ps.setInt(2, med_id);
                break;

            case 4:
                System.out.print("Enter new Category ID: ");
                int newCat = sc.nextInt();
                query = "UPDATE medicine SET category_id = ? WHERE med_id = ?";
                ps = con.prepareStatement(query);
                ps.setInt(1, newCat);
                ps.setInt(2, med_id);
                break;

            default:
                System.out.println("Invalid choice!");
                return;
        }

        rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("Medicine details updated successfully!");
        else
            System.out.println("Update failed!");
        ps.close();
    }

    // Delete medicine
    void deleteMedicine(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Medicine ID to delete: ");
        int med_id = sc.nextInt();
        sc.nextLine();

        String checkQuery = "SELECT * FROM medicine WHERE med_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, med_id);
        ResultSet rs = checkPs.executeQuery();
        if (!rs.next()) {
            System.out.println(" Medicine not found!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        System.out.print("Are you sure you want to delete this medicine? (Yes/No): ");
        String confirm = sc.next();
        if (confirm.equalsIgnoreCase("Yes")) {
            String deleteQuery = "DELETE FROM medicine WHERE med_id = ?";
            PreparedStatement ps = con.prepareStatement(deleteQuery);
            ps.setInt(1, med_id);
            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println(" Medicine deleted successfully!");
            else
                System.out.println("Failed to delete medicine.");
            ps.close();
        } 
        else {
            System.out.println(" Deletion cancelled.");
        }
    }

    // Search medicine
    void searchMedicine(Connection con, Scanner sc) throws SQLException {
        System.out.println("Search Medicine By:");
        System.out.println("1. Medicine ID");
        System.out.println("2. Medicine Name");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        String query = "";
        PreparedStatement ps = null;

        if (choice == 1) {
            System.out.print("Enter Medicine ID: ");
            int med_id = sc.nextInt();
            query = "SELECT m.*, c.category_name FROM medicine m LEFT JOIN medicine_category c ON m.category_id = c.category_id WHERE med_id = ?";
            ps = con.prepareStatement(query);
            ps.setInt(1, med_id);
        } 
        else if (choice == 2) {
            System.out.print("Enter Medicine Name: ");
            String med_name = sc.nextLine();
            query = "SELECT m.*, c.category_name FROM medicine m LEFT JOIN medicine_category c ON m.category_id = c.category_id WHERE med_name LIKE ?";
            ps = con.prepareStatement(query);
            ps.setString(1, "%" + med_name + "%");
        } 
        else {
            System.out.println(" Invalid choice!");
            return;
        }

        ResultSet rs = ps.executeQuery();
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println("\n--- Medicine Details ---");
            System.out.println("Medicine ID   : " + rs.getInt("med_id"));
            System.out.println("Medicine Name : " + rs.getString("med_name"));
            System.out.println("Brand         : " + rs.getString("brand"));
            System.out.println("Price         : " + rs.getDouble("price"));
            System.out.println("Mfg Date      : " + rs.getDate("mfg_date"));
            System.out.println("Exp Date      : " + rs.getDate("exp_date"));
            System.out.println("Category ID   : " + rs.getInt("category_id"));
            System.out.println("Category Name : " + rs.getString("category_name"));
        }
        if (!found)
            System.out.println("No matching medicine found!");
        rs.close();
        ps.close();
    }
        void medicineBelowReorderLevel(Connection con) throws SQLException {
            String query = """
                SELECT m.med_name, st.quantity, st.reorder_level
                FROM Stock st
                JOIN Medicine m ON st.med_id = m.med_id
                WHERE st.quantity < st.reorder_level;
            """;

                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(query);

                System.out.println("Medicine\tQuantity\tReorder Level");
                System.out.println("-----------------------------------------");

                while (rs.next()) {
                    System.out.printf("%s\t%d\t%d%n",
                        rs.getString("med_name"),
                        rs.getInt("quantity"),
                        rs.getInt("reorder_level"));
                }
        }
        void getExpiringMedicines(Connection con, Scanner sc) {
            try {
                System.out.print("Enter number of months to check for expiry: ");
                int months = sc.nextInt();

                // Prepare the callable statement
                CallableStatement cs = con.prepareCall("{CALL get_expiring_medicines(?)}");
                cs.setInt(1, months);

                // Execute the procedure
                boolean hasResult = cs.execute();

                if (hasResult) {
                    ResultSet rs = cs.getResultSet();

                    System.out.println("\n===== Medicines Expiring Within " + months + " Month(s) =====");
                    System.out.printf("%-10s %-25s %-20s %-15s%n", "Med_ID", "Medicine Name", "Brand", "Expiry Date");
                    System.out.println("-----------------------------------------------------------------------");

                    boolean found = false;
                    while (rs.next()) {
                        found = true;
                        int id = rs.getInt("med_id");
                        String name = rs.getString("med_name");
                        String brand = rs.getString("brand");
                        Date exp = rs.getDate("exp_date");

                        System.out.printf("%-10d %-25s %-20s %-15s%n", id, name, brand, exp);
                    }

                    if (!found) {
                        System.out.println("⚠ No medicines expiring within the next " + months + " month(s).");
                    }

                    rs.close();
                } else {
                    System.out.println("⚠ No data returned from the procedure.");
                }

                cs.close();

            } catch (SQLException e) {
                System.out.println("SQL Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

