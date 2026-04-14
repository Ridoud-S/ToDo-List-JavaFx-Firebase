package com.svja.todolist.todolistapp.model;

import com.svja.todolist.todolistapp.model.enums.TaskStatus;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;

public class Task {

    private final StringProperty               id;
    private final StringProperty               userId;
    private final StringProperty               name;
    private final StringProperty               description;
    private final ObjectProperty<TaskStatus>   status;
    private final ObjectProperty<LocalDate>    dueDate;
    private final ObjectProperty<LocalDate>    creationDate;
    private final ObservableList<String>       categories;

    // -------------------------------------------------------------------------
    // Constructores
    // -------------------------------------------------------------------------

    public Task() {
        this.id           = new SimpleStringProperty(this, "id", "");
        this.userId       = new SimpleStringProperty(this, "userId", "");
        this.name         = new SimpleStringProperty(this, "name", "");
        this.description  = new SimpleStringProperty(this, "description", "");
        this.status       = new SimpleObjectProperty<>(this, "status", TaskStatus.PENDIENTE);
        this.dueDate      = new SimpleObjectProperty<>(this, "dueDate", null);
        this.creationDate = new SimpleObjectProperty<>(this, "creationDate", LocalDate.now());
        this.categories   = FXCollections.observableArrayList();
    }

    public Task(String id,
                String userId,
                String name,
                String description,
                TaskStatus taskStatus,
                LocalDate dueDate,
                LocalDate creationDate) {

        this.id           = new SimpleStringProperty(this, "id", id);
        this.userId       = new SimpleStringProperty(this, "userId", userId);
        this.name         = new SimpleStringProperty(this, "name", name);
        this.description  = new SimpleStringProperty(this, "description", description);
        this.status       = new SimpleObjectProperty<>(this, "status", taskStatus);
        this.dueDate      = new SimpleObjectProperty<>(this, "dueDate", dueDate);
        this.creationDate = new SimpleObjectProperty<>(this, "creationDate", creationDate);
        this.categories   = FXCollections.observableArrayList();
    }

    // -------------------------------------------------------------------------
    // id
    // -------------------------------------------------------------------------

    public StringProperty idProperty() { return id; }
    public String getId() { return id.get(); }
    public void setId(String id) { this.id.set(id); }

    // -------------------------------------------------------------------------
    // userId
    // -------------------------------------------------------------------------

    public StringProperty userIdProperty() { return userId; }
    public String getUserId() { return userId.get(); }
    public void setUserId(String userId) { this.userId.set(userId); }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    public StringProperty nameProperty() { return name; }
    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }

    // -------------------------------------------------------------------------
    // description
    // -------------------------------------------------------------------------

    public StringProperty descriptionProperty() { return description; }
    public String getDescription() { return description.get(); }
    public void setDescription(String description) { this.description.set(description); }

    // -------------------------------------------------------------------------
    // status
    // -------------------------------------------------------------------------

    public ObjectProperty<TaskStatus> statusProperty() { return status; }
    public TaskStatus getStatus() { return status.get(); }
    public void setStatus(TaskStatus taskStatus) { this.status.set(taskStatus); }

    // -------------------------------------------------------------------------
    // dueDate
    // -------------------------------------------------------------------------

    public ObjectProperty<LocalDate> dueDateProperty() { return dueDate; }
    public LocalDate getDueDate() { return dueDate.get(); }
    public void setDueDate(LocalDate dueDate) { this.dueDate.set(dueDate); }

    // -------------------------------------------------------------------------
    // creationDate
    // -------------------------------------------------------------------------

    public ObjectProperty<LocalDate> creationDateProperty() { return creationDate; }
    public LocalDate getCreationDate() { return creationDate.get(); }
    public void setCreationDate(LocalDate creationDate) { this.creationDate.set(creationDate); }

    // -------------------------------------------------------------------------
    // categories
    // -------------------------------------------------------------------------

    public ObservableList<String> getCategories() { return categories; }

    public void setCategories(Iterable<String> categoryIds) {
        this.categories.clear();
        categoryIds.forEach(this.categories::add);
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Task{"
                + "id='"          + getId()        + '\''
                + ", userId='"    + getUserId()     + '\''
                + ", name='"      + getName()       + '\''
                + ", status="     + getStatus()
                + ", dueDate="    + getDueDate()
                + ", categories=" + getCategories()
                + '}';
    }
}