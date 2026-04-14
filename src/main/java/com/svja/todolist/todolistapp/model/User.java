package com.svja.todolist.todolistapp.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class User {

    private final StringProperty username;
    private final StringProperty password;
    public User(String username, String password) {
        this.username = new SimpleStringProperty(username);
        this.password = new SimpleStringProperty(password);
    }

    // --- Getters, Setters y Properties para JavaFX ---

    public String getUsername() {
        return username.get();
    }

    public void setUsername(String value) {
        this.username.set(value);
    }

    public StringProperty usernameProperty() {
        return username;
    }

    public String getPassword() {
        return password.get();
    }

    public void setPassword(String value) {
        this.password.set(value);
    }

    public StringProperty passwordProperty() {
        return password;
    }
}