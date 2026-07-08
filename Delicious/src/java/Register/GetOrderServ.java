package Register;

import java.io.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;

//@WebServlet("/GetOrderServ")
public class GetOrderServ extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("uemail") == null) {
            response.sendRedirect("index.html");
            return;
        }
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> order = 
            (List<Map<String, Object>>) session.getAttribute("currentOrder");
        
        if (order == null) {
            order = Collections.emptyList();
        }
        
        out.print("[");
        boolean first = true;
        for (Map<String, Object> item : order) {
            if (!first) out.print(",");
            out.printf("{\"name\":\"%s\",\"quantity\":%d,\"price\":%.2f}",
                      item.get("name"), item.get("quantity"), item.get("price"));
            first = false;
        }
        out.print("]");
    }
}