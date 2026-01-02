package com.smartcity.servlets;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.smartcity.config.FirebaseConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class AddIssueServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // 1) Read JSON body
        StringBuilder jsonBuffer = new StringBuilder();
        String line;
        BufferedReader reader = req.getReader();
        while ((line = reader.readLine()) != null) {
            jsonBuffer.append(line);
        }

        try {
            // 2) Parse JSON safely
            JsonObject jsonObject = JsonParser
                    .parseString(jsonBuffer.toString())
                    .getAsJsonObject();

            String title = jsonObject.has("title") ? jsonObject.get("title").getAsString() : "";
            String description = jsonObject.has("description") ? jsonObject.get("description").getAsString() : "";
            String location = jsonObject.has("location") ? jsonObject.get("location").getAsString() : "";
            String userId = jsonObject.has("userId") ? jsonObject.get("userId").getAsString() : "";

            // 3) Get Firestore instance
            Firestore db = FirebaseConfig.getFirestore();
            if (db == null) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().write("{\"error\":\"Failed to initialize Firestore\"}");
                return;
            }

            // 4) Prepare data to store
            Map<String, Object> issue = new HashMap<>();
            issue.put("title", title);
            issue.put("description", description);
            issue.put("location", location);
            issue.put("userId", userId);
            issue.put("status", "Pending");
            issue.put("createdAt", System.currentTimeMillis());

            // 5) Write to 'issues' collection with auto ID
            DocumentReference docRef = db.collection("issues").document();
            String issueId = docRef.getId();
            docRef.set(issue);

            // 6) Send success response with generated issueId
            String jsonResponse = "{"
                    + "\"message\":\"Issue submitted successfully\","
                    + "\"issueId\":\"" + issueId + "\""
                    + "}";

            resp.getWriter().write(jsonResponse);

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid JSON or Firestore error\"}");
        }
    }
}
