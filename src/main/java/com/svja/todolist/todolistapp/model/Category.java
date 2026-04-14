package com.svja.todolist.todolistapp.model;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Category {

    private final StringProperty id;
    private final StringProperty name;

    // -------------------------------------------------------------------------
    // Constructores
    // -------------------------------------------------------------------------

    public Category() {
        this.id   = new SimpleStringProperty(this, "id", "");
        this.name = new SimpleStringProperty(this, "name", "");
    }

    public Category(String id, String name) {
        this.id   = new SimpleStringProperty(this, "id", id);
        this.name = new SimpleStringProperty(this, "name", name);
    }

    // -------------------------------------------------------------------------
    // id
    // -------------------------------------------------------------------------

    public StringProperty idProperty() {
        return id;
    }

    public String getId() {
        return id.get();
    }

    public void setId(String id) {
        this.id.set(id);
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    public StringProperty nameProperty() {
        return name;
    }

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

    // -------------------------------------------------------------------------
    // Utilidades
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Category{id='" + getId() + "', name='" + getName() + "'}";
    }
}
