package Register;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;


public class OrderHistoryServ extends HttpServlet {

    /**
     *
     * @param request
     * @param response
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        
        // 1. Check session
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("uemail") == null) {
            response.sendRedirect("index.html");
            return;
        }
        
        String email = (String) session.getAttribute("uemail");
        
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            // 2. Database connection
            Class.forName("com.mysql.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/delicious", "root", "root");
            
            // 3. SQL query with proper joins
            String sql = "SELECT o.order_id, m.name, o.quantity, o.order_date, o.payment_status " +
                        "FROM orders o JOIN menu m ON o.item_id = m.item_id " +
                        "WHERE o.user_email = ? ORDER BY o.order_date DESC";
            
            ps = con.prepareStatement(sql);
            ps.setString(1, email);
            rs = ps.executeQuery();
            
            // 4. Build HTML response
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>My Orders</title>");
            out.println("<style>");
            out.println("body { font-family: Arial; margin: 20px; }");
            out.println("table { width: 100%; border-collapse: collapse; margin-top: 20px; }");
            out.println("th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }");
            out.println("th { background-color: #d32f2f; color: white; }");
            out.println("a { color: #d32f2f; text-decoration: none; }");
            out.println("a:hover { text-decoration: underline; }");
            out.println("</style></head><body>");
            out.println("<h1>My Orders</h1>");
            //out.println("<a href='menu.html'>&larr; Back to Menu</a>");
            
            // Check if there are any orders first
            if (!rs.isBeforeFirst()) {
                out.println("<p>No orders found.</p>");
            } else {
                out.println("<table>");
                out.println("<tr><th>Order ID</th><th>Item</th><th>Quantity</th><th>Date</th><th>Status</th></tr>");
                
                // Process each order
                while (rs.next()) {
                    out.println("<tr>");
                    out.println("<td>" + rs.getInt("order_id") + "</td>");
                    out.println("<td>" + rs.getString("name") + "</td>");
                    out.println("<td>" + rs.getInt("quantity") + "</td>");
                    out.println("<td>" + rs.getTimestamp("order_date") + "</td>");
                    // Fix payment status display
out.println("<td>" + ("PAID".equals(rs.getString("payment_status")) ? "Paid" : "Pending") + "</td>");
                    out.println("</tr>");
                }
                
                out.println("</table>");
            }
            
            out.println("</body></html>");
            
        } catch (ClassNotFoundException e) {
            out.println("<p>Error: Database driver not found</p>");
        } catch (SQLException e) {
            out.println("<p>Database error: " + e.getMessage() + "</p>");
        } finally {
            // Close resources
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (ps != null) ps.close(); } catch (SQLException e) {}
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }
    }
}