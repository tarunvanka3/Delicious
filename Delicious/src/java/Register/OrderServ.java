package Register;

import java.io.*;
import java.io.PrintWriter;
import java.sql.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class OrderServ extends HttpServlet {

    List<Map<String, Object>> orderedItems = new ArrayList<>();

   protected void processRequest(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
    
    // First check session
    HttpSession session = request.getSession(false);
    if (session == null || session.getAttribute("uemail") == null) {
        response.sendRedirect("index.html?error=session_expired");
        return;
    }
    PrintWriter out = response.getWriter();
    System.out.println("Session in OrderServ: " + session);
    if (session != null) {
        System.out.println("Session attributes: " + Collections.list(session.getAttributeNames()));
    }
    
    if (session == null || session.getAttribute("uemail") == null) {
        System.out.println("No valid session - redirecting to login");
        response.sendRedirect("index.html");
        return;
    }
    
    String userEmail = (String) session.getAttribute("uemail");
    System.out.println("Processing order for: " + userEmail);
        
        Connection con = null;
        PreparedStatement pst = null;
        try {
            Class.forName("com.mysql.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/delicious", "root", "root");
            
            // Process parameters
            Enumeration<String> params = request.getParameterNames();
            boolean orderPlaced = false;
            
            while (params.hasMoreElements()) {
                String paramName = params.nextElement();
                if (paramName.startsWith("item_")) {
                    String quantityStr = request.getParameter(paramName);
                    if (quantityStr != null && !quantityStr.isEmpty()) {
                        int quantity = Integer.parseInt(quantityStr);
                        if (quantity > 0) {
                            int itemId = Integer.parseInt(paramName.substring(5));
                            String sql = "INSERT INTO orders (user_email, item_id, quantity, order_date) VALUES (?, ?, ?, NOW())";
                            pst = con.prepareStatement(sql);
                            pst.setString(1, userEmail);
                            pst.setInt(2, itemId);
                            pst.setInt(3, quantity);
                            pst.executeUpdate();
                            pst.close();
                            orderPlaced = true;
                            if (quantity > 0) {
    Map<String, Object> item = new HashMap<>();
    item.put("item_id", itemId);
    item.put("quantity", quantity);
    // Get item details from menu table
    String itemSql = "SELECT name, price FROM menu WHERE item_id = ?";
    try (PreparedStatement itemStmt = con.prepareStatement(itemSql)) {
        itemStmt.setInt(1, itemId);
        try (ResultSet itemRs = itemStmt.executeQuery()) {
            if (itemRs.next()) {
                item.put("name", itemRs.getString("name"));
                item.put("price", itemRs.getDouble("price"));
                orderedItems.add(item);
            }
        }
    }
}
                        }
                    }
                }  
            }
            
            // Build response HTML
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Order Status</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 40px; }");
            out.println(".container { max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd; border-radius: 5px; }");
            out.println(".success { color: green; }");
            out.println(".error { color: red; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");
           request.getSession().setAttribute("currentOrder", orderedItems);
           response.sendRedirect("payment.html");
 
           // Add session attribute for current order
session.setAttribute("currentOrder", orderedItems);
response.sendRedirect("payment.html");
           
            if (orderPlaced) {
                out.println("<h1 class='success'>Order Placed Successfully!</h1>");
                out.println("<p>Thank you for your order. We're preparing your food!</p>");
    out.println("<a href='my-orders.html'>View Your Orders</a>");
    
    // OR redirect directly (uncomment if preferred)
    // response.sendRedirect("my-orders.html");
}
            else {
                out.println("<h1 class='error'>No Items Selected</h1>");
                out.println("<p>You didn't select any items to order.</p>");
            }
            
            out.println("<p><a href='menu.html'>Back to Menu</a></p>");
            out.println("</div>");
            out.println("</body>");
            out.println("</html>");
            
        } catch (Exception e) {
            // Error handling
            out.println("<h1>Error Processing Order</h1>");
            out.println("<p>" + e.getMessage() + "</p>");
            e.printStackTrace();
        } finally {
            try { if (pst != null) pst.close(); } catch (SQLException e) {}
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}