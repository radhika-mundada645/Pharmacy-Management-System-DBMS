package Mini_project;


import java.sql.*;
import java.time.LocalDate;
import java.util.Scanner;

public class purchase_order {

    // ✅ Insert a new purchase order
    void insertPurchaseOrder(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Order ID: ");
        int order_id = sc.nextInt();

        // Check if order_id already exists
        String checkQuery = "SELECT order_id FROM purchase_order WHERE order_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, order_id);
        ResultSet rs = checkPs.executeQuery();
        if (rs.next()) {
            System.out.println("⚠️ Order ID already exists!");
            rs.close();
            checkPs.close();
            return;
        }
        rs.close();
        checkPs.close();

        // Get details for new order
        System.out.print("Enter Supplier ID: ");
        int supp_id = sc.nextInt();

        System.out.print("Enter Employee ID: ");
        int emp_id = sc.nextInt();

        System.out.print("Enter Medicine ID: ");
        int med_id = sc.nextInt();

        System.out.print("Enter Quantity: ");
        int quantity = sc.nextInt();

        System.out.print("Enter Total Cost: ");
        double total_cost = sc.nextDouble();
        sc.nextLine(); // consume newline

        System.out.print("Enter Order Status (e.g. Pending/Completed): ");
        String status = sc.nextLine();

        LocalDate orderDate = LocalDate.now(); // Current date

        String insertQuery = """
            INSERT INTO purchase_order 
            (order_id, supp_id, emp_id, order_date, quantity, total_cost, status, med_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

        PreparedStatement ps = con.prepareStatement(insertQuery);
        ps.setInt(1, order_id);
        ps.setInt(2, supp_id);
        ps.setInt(3, emp_id);
        ps.setDate(4, Date.valueOf(orderDate));
        ps.setInt(5, quantity);
        ps.setDouble(6, total_cost);
        ps.setString(7, status);
        ps.setInt(8, med_id);

        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("✅ Purchase order added successfully!");
        else
            System.out.println("⚠️ Failed to add purchase order.");

        ps.close();
    }

    // ✅ View all purchase orders
    void viewPurchaseOrders(Connection con) throws SQLException {
        String query = "SELECT * FROM purchase_order";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(query);

        System.out.println("\n------ Purchase Orders ------");
        while (rs.next()) {
            System.out.println("Order ID: " + rs.getInt("order_id"));
            System.out.println("Supplier ID: " + rs.getInt("supp_id"));
            System.out.println("Employee ID: " + rs.getInt("emp_id"));
            System.out.println("Medicine ID: " + rs.getInt("med_id"));
            System.out.println("Order Date: " + rs.getDate("order_date"));
            System.out.println("Quantity: " + rs.getInt("quantity"));
            System.out.println("Total Cost: " + rs.getDouble("total_cost"));
            System.out.println("Status: " + rs.getString("status"));
            System.out.println("------------------------------");
        }

        rs.close();
        st.close();
    }

    // ✅ Update order details (quantity, cost, status)
    void updatePurchaseOrder(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Order ID to update: ");
        int order_id = sc.nextInt();

        // Step 1: Check current status of the order
        String checkQuery = "SELECT status FROM purchase_order WHERE order_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkQuery);
        checkPs.setInt(1, order_id);
        ResultSet rs = checkPs.executeQuery();

        if (!rs.next()) {
            System.out.println("⚠️ Order ID not found.");
            checkPs.close();
            return;
        }

        String currentStatus = rs.getString("status");
        if ("Confirmed".equalsIgnoreCase(currentStatus)) {
            System.out.println("❌ Cannot update this order as its status is already 'Confirmed'.");
            checkPs.close();
            return;
        }

        checkPs.close();

        // Step 2: Proceed with update if not confirmed
        System.out.print("Enter new Quantity: ");
        int new_quantity = sc.nextInt();

        System.out.print("Enter new Total Cost: ");
        double new_total_cost = sc.nextDouble();
        sc.nextLine(); // Consume newline

        System.out.print("Enter new Status: ");
        String new_status = sc.nextLine();

        String updateQuery = """
            UPDATE purchase_order
            SET quantity = ?, total_cost = ?, status = ?
            WHERE order_id = ?
        """;
        PreparedStatement ps = con.prepareStatement(updateQuery);
        ps.setInt(1, new_quantity);
        ps.setDouble(2, new_total_cost);
        ps.setString(3, new_status);
        ps.setInt(4, order_id);

        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("✅ Purchase order updated successfully!");
        else
            System.out.println("⚠️ Update failed.");

        ps.close();
    }


    // ✅ Top Customer (optional report)
    public void getTopCustomer(Connection con) throws SQLException {
        String query = """
            SELECT c.cust_name, COUNT(s.sales_id) AS total_purchases
            FROM customer c
            JOIN sales s ON c.cust_id = s.cust_id
            GROUP BY c.cust_name
            ORDER BY total_purchases DESC
            LIMIT 1;
        """;

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(query);

        if (rs.next()) {
            System.out.println("Top Customer: " + rs.getString("cust_name"));
            System.out.println("Total Purchases: " + rs.getInt("total_purchases"));
        } else {
            System.out.println("No data found.");
        }

        rs.close();
        st.close();
    }

    // ✅ Supplier with Most Medicines
    void supplierWithMostMedicine(Connection con) throws SQLException {
        String query = """
            SELECT s.supp_name, COUNT(st.med_id) AS total_medicines
            FROM stock st
            JOIN supplier s ON st.supp_id = s.supp_id
            GROUP BY s.supp_name
            ORDER BY total_medicines DESC
            LIMIT 1;
        """;

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(query);

        if (rs.next()) {
            System.out.println("Top Supplier: " + rs.getString("supp_name"));
            System.out.println("Total Medicines: " + rs.getInt("total_medicines"));
        } else {
            System.out.println("No data found.");
        }

        rs.close();
        st.close();
    }
    void showUnconfirmedOrders(Connection con) throws SQLException {
        String query = """
            SELECT p.order_id, e.emp_name, s.supp_name, p.quantity, p.total_cost, p.status
            FROM purchase_order p
            JOIN employee e ON p.emp_id = e.emp_id
            JOIN supplier s ON p.supp_id = s.supp_id
            WHERE p.status <> 'Confirmed'
        """;

        PreparedStatement ps = con.prepareStatement(query);
        ResultSet rs = ps.executeQuery();

        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.printf("Order ID: %d | Employee: %s | Supplier: %s | Qty: %d | Cost: %.2f | Status: %s%n",
                rs.getInt("order_id"),
                rs.getString("emp_name"),
                rs.getString("supp_name"),
                rs.getInt("quantity"),
                rs.getDouble("total_cost"),
                rs.getString("status"));
        }
        if (!found) System.out.println("✅ All orders are confirmed.");

        rs.close();
        ps.close();
    }

    void showOrdersByEmployee(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Employee ID: ");
        int empId = sc.nextInt();

        String query = """
            SELECT p.order_id, e.emp_name, p.order_date, p.quantity, p.total_cost, p.status
            FROM purchase_order p
            JOIN employee e ON p.emp_id = e.emp_id
            WHERE e.emp_id = ?
        """;

        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, empId);
        ResultSet rs = ps.executeQuery();

        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.printf("Order ID: %d | Employee: %s | Date: %s | Qty: %d | Cost: %.2f | Status: %s%n",
                rs.getInt("order_id"),
                rs.getString("emp_name"),
                rs.getDate("order_date"),
                rs.getInt("quantity"),
                rs.getDouble("total_cost"),
                rs.getString("status"));
        }
        if (!found) System.out.println("⚠️ No orders found for this employee.");

        rs.close();
        ps.close();
    }

}
