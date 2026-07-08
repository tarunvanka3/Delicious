package Register;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;


public class PaymentServ extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Check session
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("uemail") == null) {
            response.sendRedirect("index.html");
            return;
        }
        
        String email = (String) session.getAttribute("uemail");
        String paymentMethod = request.getParameter("payment-method");
        
        Connection con = null;
        PreparedStatement ps = null;
        
        try {
            Class.forName("com.mysql.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/delicious", "root", "root");
            
            // 1. Update orders with payment status
            String updateSql = "UPDATE orders SET payment_status = 'PAID', payment_method = ? WHERE user_email = ? AND payment_status IS NULL";
            ps = con.prepareStatement(updateSql);
            ps.setString(1, paymentMethod);
            ps.setString(2, email);
            ps.executeUpdate();
            
            // 2. Redirect to confirmation page
            response.sendRedirect("payment-confirmation.html");
            session.removeAttribute("currentOrder");
            
            // Add order confirmation
session.removeAttribute("currentOrder");
response.sendRedirect("payment-confirmation.html");
            
        } catch (Exception e) {
            response.sendRedirect("payment.html?error=1");
            e.printStackTrace();
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException e) {}
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}