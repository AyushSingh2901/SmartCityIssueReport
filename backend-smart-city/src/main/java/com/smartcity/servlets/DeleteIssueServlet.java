package com.smartcity.servlets;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.smartcity.config.FirebaseConfig;
import com.smartcity.security.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import java.io.IOException;

public class DeleteIssueServlet extends HttpServlet {

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");

        try {
            // ✅ 1. VERIFY JWT TOKEN
            String authHeader = request.getHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\":\"Missing token\"}");
                return;
            }

            String token = authHeader.substring(7); // REMOVE "Bearer "
            Claims claims = JwtUtil.validateToken(token);

            String role = claims.get("role", String.class);

            // ✅ ✅ FIX: ROLE MUST MATCH "admin" (LOWERCASE)
            if (!"admin".equals(role)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"error\":\"Admin access required\"}");
                return;
            }

            // ✅ 2. READ ISSUE ID FROM URL
            String issueId = request.getParameter("id");

            if (issueId == null || issueId.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"error\":\"Missing issue ID\"}");
                return;
            }

            Firestore db = FirebaseConfig.getFirestore();

            DocumentSnapshot doc =
                    db.collection("issues").document(issueId).get().get();

            if (!doc.exists()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"error\":\"Issue not found\"}");
                return;
            }

            // ✅ 3. DELETE ISSUE
            db.collection("issues").document(issueId).delete().get();

            response.getWriter().write(
                    "{\"message\":\"Issue deleted successfully\"}"
            );

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(
                    "{\"error\":\"" + e.getMessage() + "\"}"
            );
        }
    }
}
