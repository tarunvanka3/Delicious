package Register;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class MenuServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            // Check if user is logged in
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userEmail") == null) {
                response.sendRedirect("index.html");
                return;
            }

            Connection con = null;
            Statement st = null;
            try {
                Class.forName("com.mysql.jdbc.Driver");
                con = DriverManager.getConnection("jdbc:mysql://localhost:3306/delicious", "root", "root");
                st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM menu");
                
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head>");
                out.println("<title>Our Menu</title>");
                out.println("<style>");
                out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
                out.println(".menu-item { border: 1px solid #ddd; padding: 15px; margin-bottom: 10px; }");
                out.println("</style>");
                out.println("</head>");
                out.println("<body>");
                out.println("<h1>Delicious Menu</h1>");
                out.println("<form action='OrderServ' method='post'>");
                
                while (rs.next()) {
                    int itemId = rs.getInt("item_id");
                    String name = rs.getString("name");
                    String description = rs.getString("description");
                    double price = rs.getDouble("price");
                    
                    out.println("<div class='menu-item'>");
                    out.println("<h3>" + name + " - $" + price + "</h3>");
                    out.println("<p>" + description + "</p>");
                    out.println("<label>Quantity: </label>");
                    out.println("<input type='number' name='item_" + itemId + "' min='0' value='0' style='width: 60px;'>");
                    out.println("</div>");
                }
                
                out.println("<br><input type='submit' value='Place Order' style='padding: 10px 20px;'>");
                out.println("</form>");
                out.println("</body>");
                out.println("</html>");
            } catch (Exception e) {
                out.println("Error: " + e.getMessage());
            } finally {
                try { if (st != null) st.close(); } catch (SQLException e) {}
                try { if (con != null) con.close(); } catch (SQLException e) {}
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}