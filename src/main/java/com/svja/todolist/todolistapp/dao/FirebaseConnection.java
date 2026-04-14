package com.svja.todolist.todolistapp.dao;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import java.io.FileInputStream;
import java.io.IOException;

public class FirebaseConnection {
    private static Firestore db;

    public static Firestore getFirestore() {
        if (db == null) {
            try {
                FileInputStream serviceAccount =
                        new FileInputStream("src/main/resources/todolist-javafx-321be-firebase-adminsdk-fbsvc-500750d753.json");


                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();

                FirebaseApp.initializeApp(options);
                db = FirestoreClient.getFirestore();
                System.out.println("Conexión a Firestore establecida con éxito.");

            } catch (IOException e) {

                System.err.println("Error crítico al inicializar Firebase: " + e.getMessage());
            }
        }
        return db;
    }
}