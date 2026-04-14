package com.svja.todolist.todolistapp.controller;

import com.svja.todolist.todolistapp.dao.UserDAO;
import com.svja.todolist.todolistapp.model.User;
import com.svja.todolist.todolistapp.session.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField     txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label         lblMessage;
    @FXML private Button        btnLogin;

    private UserDAO userDAO;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();
    }

    @FXML
    public void handleLogin() {
        String user = txtUsername.getText();
        String pass = txtPassword.getText();

        if (user.isBlank() || pass.isBlank()) {
            lblMessage.setText("Por favor, llena todos los campos.");
            return;
        }

        lblMessage.setStyle("-fx-text-fill: #475569;");
        lblMessage.setText("Autenticando...");
        btnLogin.setDisable(true);

        javafx.concurrent.Task<User> loginTask = userDAO.authenticate(user, pass);

        loginTask.setOnSucceeded(e -> {
            User loggedUser = loginTask.getValue();
            UserSession.getInstance().setLoggedUser(loggedUser);

            lblMessage.setStyle("-fx-text-fill: #16A34A;");
            lblMessage.setText("¡Éxito! Redirigiendo...");

            try {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                        getClass().getResource("/com/svja/todolist/todolistapp/DashboardView.fxml")
                );
                javafx.scene.Parent root = loader.load();

                javafx.scene.Scene scene = new javafx.scene.Scene(root, 1050, 660);
                scene.getStylesheets().add(
                        getClass().getResource("/styles.css").toExternalForm()
                );

                javafx.stage.Stage stage = (javafx.stage.Stage) btnLogin.getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle("ToDo List - Mis Tareas (" + loggedUser.getUsername() + ")");
                stage.setResizable(true);
                stage.centerOnScreen();

            } catch (java.io.IOException ex) {
                ex.printStackTrace();
                lblMessage.setText("Error al cargar la pantalla principal.");
            }
        });

        loginTask.setOnFailed(e -> {
            lblMessage.setStyle("-fx-text-fill: #DC2626;");
            lblMessage.setText(loginTask.getException().getMessage());
            btnLogin.setDisable(false);
            loginTask.getException().printStackTrace();
        });

        new Thread(loginTask).start();
    }

    @FXML
    public void handleRegister() {
        String user = txtUsername.getText();
        String pass = txtPassword.getText();

        if (user.isBlank() || pass.isBlank()) {
            lblMessage.setStyle("-fx-text-fill: #DC2626;");
            lblMessage.setText("Llena usuario y contraseña para registrarte.");
            return;
        }

        lblMessage.setStyle("-fx-text-fill: #475569;");
        lblMessage.setText("Creando usuario en la nube...");
        btnLogin.setDisable(true);

        javafx.concurrent.Task<Void> registerTask = userDAO.registerUser(user, pass);

        registerTask.setOnSucceeded(e -> {
            lblMessage.setStyle("-fx-text-fill: #16A34A;");
            lblMessage.setText("¡Usuario creado! Ahora puedes darle a 'Entrar'.");
            btnLogin.setDisable(false);
        });

        registerTask.setOnFailed(e -> {
            lblMessage.setStyle("-fx-text-fill: #DC2626;");
            lblMessage.setText(registerTask.getException().getMessage());
            btnLogin.setDisable(false);
            registerTask.getException().printStackTrace();
        });

        new Thread(registerTask).start();
    }
}