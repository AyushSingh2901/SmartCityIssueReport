package com.smartcity.servlets;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.smartcity.config.FirebaseConfig;
import com.smartcity.security.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;

public class UpdateIssueStatusServlet extends HttpServlet {

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");

        try {

            // ✅ 1. VERIFY ADMIN JWT TOKEN
            String authHeader = request.getHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.setStatus(401);
                response.getWriter().write("{\"error\":\"Missing token\"}");
                return;
            }

            String token = authHeader.substring(7);
            Claims claims = JwtUtil.validateToken(token);

            String role = claims.get("role", String.class);

            if (!"ADMIN".equals(role)) {
                response.setStatus(403);
                response.getWriter().write("{\"error\":\"Access denied\"}");
                return;
            }

            // ✅ 2. READ JSON BODY
            BufferedReader reader = request.getReader();
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            JSONObject json = new JSONObject(sb.toString());

            String issueId = json.getString("issueId");
            String status = json.getString("status");

            Firestore db = FirebaseConfig.getFirestore();

            // ✅ 3. FETCH ISSUE
            DocumentSnapshot doc =
                    db.collection("issues").document(issueId).get().get();

            if (!doc.exists()) {
                response.setStatus(404);
                response.getWriter().write("{\"error\":\"Issue not found\"}");
                return;
            }

            // ✅ 4. UPDATE ISSUE STATUS
            db.collection("issues")
                    .document(issueId)
                    .update("status", status)
                    .get();

            // ✅ 5. SEND PUSH NOTIFICATION IF RESOLVED
            if ("RESOLVED".equalsIgnoreCase(status)) {

                String userId = doc.getString("userId");
                String title = doc.getString("title");

                if (userId != null) {
                    DocumentSnapshot userDoc =
                            db.collection("users").document(userId).get().get();

                    if (userDoc.exists()) {

                        String fcmToken = userDoc.getString("fcmToken");

                        if (fcmToken != null && !fcmToken.isEmpty()) {

                            Message message = Message.builder()
                                    .setToken(fcmToken)
                                    .setNotification(
                                            Notification.builder()
                                                    .setTitle("Issue Resolved ✅")
                                                    .setBody("Your issue \"" + title + "\" has been resolved.")
                                                    .build()
                                    )
                                    .putData("issueId", issueId)
                                    .build();

                            FirebaseMessaging.getInstance().send(message);
                        }
                    }
                }
            }

            // ✅ 6. FINAL RESPONSE
            response.getWriter().write(
                    "{\"message\":\"Status updated successfully\"}"
            );

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
            response.getWriter().write(
                    "{\"error\":\"" + e.getMessage() + "\"}"
            );
        }
    }
}
