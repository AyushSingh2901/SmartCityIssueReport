package com.smartcity.servlets;

import com.google.cloud.firestore.*;
import com.smartcity.config.FirebaseConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.*;

public class GetIssuesServlet extends HttpServlet {

    private Firestore db;

    @Override
    public void init() {
        db = FirebaseConfig.getFirestore();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        resp.setContentType("application/json");

        try {
            CollectionReference issuesRef = db.collection("issues");
            QuerySnapshot snapshot = issuesRef.get().get();

            List<Map<String, Object>> issuesList = new ArrayList<>();

            for (DocumentSnapshot doc : snapshot.getDocuments()) {
                Map<String, Object> issue = doc.getData();
                issue.put("id", doc.getId());
                issuesList.add(issue);
            }

            String json = new com.google.gson.Gson().toJson(issuesList);
            resp.getWriter().write(json);

        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"Failed to fetch issues\"}");
            e.printStackTrace();
        }
    }
}
