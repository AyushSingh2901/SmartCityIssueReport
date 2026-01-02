package com.smartcity.servlets;

import com.smartcity.security.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;        // ✅ FIX 1
import java.util.HashMap;   // ✅ FIX 1

public class AdminLoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");

        // ✅ Read JSON body
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }

        try {
            JSONObject json = new JSONObject(sb.toString());
            String username = json.getString("username");   // ✅ EXISTS
            String password = json.getString("password");

            // ✅ HARD-CODED ADMIN (for now)
            if (username.equals("admin") && password.equals("admin123")) {

                String token = JwtUtil.generateToken(username, "ADMIN");

                response.getWriter().write(
                        "{ \"token\": \"" + token + "\" }"
                );

            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{ \"error\": \"Invalid credentials\" }");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{ \"error\": \"Invalid request\" }");
        }
    }
}
