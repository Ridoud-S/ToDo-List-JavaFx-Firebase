package com.svja.todolist.todolistapp.dao;

import com.google.cloud.firestore.*;
import com.svja.todolist.todolistapp.model.Task;
import com.svja.todolist.todolistapp.model.enums.TaskStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class TaskDAO {

    private static final String COLLECTION = "tasks";

    private final Firestore db;

    public TaskDAO() {
        this.db = FirebaseConnection.getFirestore();
    }

    // =========================================================================
    // 1. SAVE
    // =========================================================================

    public javafx.concurrent.Task<Void> saveTask(Task task) {
        return new javafx.concurrent.Task<>() {
            @Override
            protected Void call() throws ExecutionException, InterruptedException {
                Map<String, Object> data = toMap(task);

                if (task.getId() == null || task.getId().isBlank()) {
                    DocumentReference ref = db.collection(COLLECTION).document();
                    ref.set(data).get();
                    javafx.application.Platform.runLater(() -> task.setId(ref.getId()));
                } else {
                    db.collection(COLLECTION)
                            .document(task.getId())
                            .set(data)
                            .get();
                }
                return null;
            }
        };
    }

    // =========================================================================
    // 2. GET TASKS BY USER
    // =========================================================================

    public javafx.concurrent.Task<List<Task>> getTasksByUser(String userId) {
        return new javafx.concurrent.Task<>() {
            @Override
            protected List<Task> call() throws ExecutionException, InterruptedException {
                QuerySnapshot snapshot = db.collection(COLLECTION)
                        .whereEqualTo("userId", userId)
                        .get()
                        .get();

                List<Task> result = new ArrayList<>();
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    result.add(fromDocument(doc));
                }
                return result;
            }
        };
    }

    // =========================================================================
    // 3. UPDATE
    // =========================================================================

    public javafx.concurrent.Task<Void> updateTask(Task task) {
        return new javafx.concurrent.Task<>() {
            @Override
            protected Void call() throws ExecutionException, InterruptedException {
                if (task.getId() == null || task.getId().isBlank()) {
                    throw new IllegalArgumentException(
                            "No se puede actualizar una tarea sin ID.");
                }
                db.collection(COLLECTION)
                        .document(task.getId())
                        .set(toMap(task))
                        .get();
                return null;
            }
        };
    }

    // =========================================================================
    // 4. DELETE
    // =========================================================================

    public javafx.concurrent.Task<Void> deleteTask(String taskId) {
        return new javafx.concurrent.Task<>() {
            @Override
            protected Void call() throws ExecutionException, InterruptedException {
                if (taskId == null || taskId.isBlank()) {
                    throw new IllegalArgumentException(
                            "El ID de la tarea no puede ser nulo o vacío.");
                }
                db.collection(COLLECTION)
                        .document(taskId)
                        .delete()
                        .get();
                return null;
            }
        };
    }

    // =========================================================================
    // Helpers privados
    // =========================================================================

    private Map<String, Object> toMap(Task task) {
        Map<String, Object> map = new HashMap<>();

        map.put("userId",       task.getUserId());
        map.put("name",         task.getName());
        map.put("description",  task.getDescription());
        map.put("status",       task.getStatus() != null
                ? task.getStatus().name()
                : TaskStatus.PENDIENTE.name());
        map.put("dueDate",      task.getDueDate() != null
                ? task.getDueDate().toString()
                : null);
        map.put("creationDate", task.getCreationDate() != null
                ? task.getCreationDate().toString()
                : LocalDate.now().toString());
        map.put("categories",   new ArrayList<>(task.getCategories()));

        return map;
    }

    private Task fromDocument(DocumentSnapshot doc) {
        String id          = doc.getId();
        String userId      = doc.getString("userId");
        String name        = doc.getString("name");
        String description = doc.getString("description");

        TaskStatus status;
        try {
            String rawStatus = doc.getString("status");
            status = (rawStatus != null)
                    ? TaskStatus.valueOf(rawStatus)
                    : TaskStatus.PENDIENTE;
        } catch (IllegalArgumentException e) {
            status = TaskStatus.PENDIENTE;
        }

        LocalDate dueDate      = parseDate(doc.getString("dueDate"));
        LocalDate creationDate = parseDate(doc.getString("creationDate"));

        Task task = new Task(id, userId, name, description, status, dueDate, creationDate);

        @SuppressWarnings("unchecked")
        List<String> cats = (List<String>) doc.get("categories");
        if (cats != null) {
            task.getCategories().setAll(cats);
        }

        return task;
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return LocalDate.parse(raw);
        } catch (Exception e) {
            return null;
        }
    }
}