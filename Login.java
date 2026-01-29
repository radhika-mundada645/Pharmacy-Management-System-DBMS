package Mini_project;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import com.mysql.cj.xdevapi.Statement;

public class Login {
    Scanner sc = new Scanner(System.in);

    // 1. Verify Login
    boolean verifyLogin(Connection con) {
        try {
            System.out.print("Enter username: ");
            String username = sc.next();

            System.out.print("Enter password: ");
            String password = sc.next();

            String query = "SELECT * FROM login WHERE username = ? AND password = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("✅ Login Successful! Welcome, " + username);
                return true;
            } else {
                System.out.println("❌ Invalid username or password!");
                return false;
            }
        } catch (Exception e) {
            System.out.println("⚠ Error during login: " + e.getMessage());
            return false;
        }
    }

    // 2. Update Password
    void updatePassword(Connection con, Scanner sc) {
        try {
            sc.nextLine(); // Clear buffer
            System.out.print("Enter your username: ");
            String username = sc.nextLine();

            System.out.print("Enter your current password: ");
            String oldPass = sc.nextLine();

            System.out.print("Enter your new password: ");
            String newPass = sc.nextLine();

            // Prepare CallableStatement for stored procedure
            CallableStatement cs = con.prepareCall("{CALL updatePasswordProc(?, ?, ?)}");

            // Set input parameters
            cs.setString(1, username);
            cs.setString(2, oldPass);
            cs.setString(3, newPass);

            // Execute the procedure
            boolean hasResult = cs.execute();

            // Check for returned message
            if (hasResult) {
                ResultSet rs = cs.getResultSet();
                if (rs.next()) {
                    System.out.println("\n" + rs.getString("message"));
                }
                rs.close();
            } else {
                System.out.println("⚠ No response from the database.");
            }

            cs.close();

        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    void ManagerPaymentView(Connection con,Scanner sc) {
    	PreparedStatement st = null;
    	ResultSet rs = null;
        try {
        	 String query = "SELECT * FROM manager_payment_view";
        	 st = con.prepareStatement(query);
             rs = st.executeQuery(query);

            // Step 5: Display formatted results
            System.out.println("------ Payment Details (Managers Only) ------");
            System.out.printf("%-10s %-15s %-10s %-10s %-12s %-10s %-10s %-10s%n",
                    "Emp_ID", "Emp_Name", "Pay_ID", "Sales_ID", "Pay_Date", "Amount", "Mode", "Status");

            while (rs.next()) {
                System.out.printf("%-10d %-15s %-10d %-10d %-12s %-10.2f %-10s %-10s%n",
                        rs.getInt("emp_id"),
                        rs.getString("emp_name"),
                        rs.getInt("payment_id"),
                        rs.getInt("sales_id"),
                        rs.getDate("pay_date"),
                        rs.getDouble("amt"),
                        rs.getString("mode"),
                        rs.getString("status"));
            }
            rs.close();
            st.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
    }
}
