package com.svja.todolist.todolistapp;

import com.svja.todolist.todolistapp.dao.FirebaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ToDoApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ToDoApp.class.getResource("LoginView.fxml"));
        Parent root = fxmlLoader.load();

        Scene scene = new Scene(root, 400, 450);
        scene.getStylesheets().add(ToDoApp.class.getResource("/styles.css").toExternalForm());
        stage.setTitle("ToDo List - Inicio de Sesión");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        System.out.println("Iniciando motor de aplicación...");
        FirebaseConnection.getFirestore();
        launch(args);
    }
}