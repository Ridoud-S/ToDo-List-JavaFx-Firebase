package com.svja.todolist.todolistapp.dao;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.svja.todolist.todolistapp.exception.AuthenticationException;

import com.svja.todolist.todolistapp.model.User;
import javafx.scene.control.Alert;
import org.mindrot.jbcrypt.BCrypt;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class UserDAO {

    private static final String COLLECTION = "users";

    private final Firestore db;

    public UserDAO() {
        this.db = FirebaseConnection.getFirestore();
    }

    // =========================================================================
    // 1. REGISTER
    // =========================================================================

    public javafx.concurrent.Task<Void> registerUser(String username, String rawPassword) {
        return new javafx.concurrent.Task<>() {
            @Override
            protected Void call() throws Exception {
                DocumentSnapshot doc = db.collection(COLLECTION)
                        .document(username)
                        .get()
                        .get();

                if (doc.exists()) {
                    throw new Exception("El usuario '" + username + "' ya está registrado.");
                }

                String hashedPassword = BCrypt.hashpw(rawPassword, BCrypt.gensalt());

                Map<String, Object> data = new HashMap<>();
                data.put("username", username);
                data.put("password", hashedPassword);

                db.collection(COLLECTION)
                        .document(username)
                        .set(data)
                        .get();

                return null;
            }
        };
    }

    // =========================================================================
    // 2. AUTHENTICATE  →  Task<User>
    // =========================================================================

    public javafx.concurrent.Task<User> authenticate(String username, String rawPassword) {
        return new javafx.concurrent.Task<>() {
            @Override
            protected User call() throws ExecutionException, InterruptedException {
                DocumentSnapshot doc = db.collection(COLLECTION)
                        .document(username)
                        .get()
                        .get();

                if (!doc.exists()) {
                    throw new AuthenticationException(
                            "El usuario '" + username + "' no existe.");
                }

                String storedHash = doc.getString("password");

                if (storedHash == null || storedHash.isBlank()) {
                    throw new AuthenticationException(
                            "El usuario '" + username + "' no tiene contraseña registrada.");
                }

                if (!BCrypt.checkpw(rawPassword, storedHash)) {
                    throw new AuthenticationException(
                            "Contraseña incorrecta para el usuario '" + username + "'.");
                }

                return new User(username, storedHash);
            }
        };
    }



    private Alert showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert;
    }
}