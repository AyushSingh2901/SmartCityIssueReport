package com.smartcity.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.FileInputStream;

@WebListener
public class FirebaseConfig implements ServletContextListener {

    private static Firestore firestore;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            FileInputStream serviceAccount =
                    new FileInputStream("D:/SmartCityBackend/backend-smart-city/src/main/resources/serviceAccountKey.json");

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
                System.out.println("✅ FIREBASE INITIALIZED");
            }

            firestore = FirestoreClient.getFirestore();

        } catch (Exception e) {
            System.out.println("❌ FIREBASE INIT FAILED");
            e.printStackTrace();
        }
    }

    // ✅✅✅ THIS METHOD IS WHAT YOUR BUILD IS MISSING ✅✅✅
    public static Firestore getFirestore() {
        return firestore;
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("Firebase Shutdown");
    }
}
