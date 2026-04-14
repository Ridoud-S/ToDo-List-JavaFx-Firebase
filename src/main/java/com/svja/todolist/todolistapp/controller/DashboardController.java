package com.svja.todolist.todolistapp.controller;

import com.svja.todolist.todolistapp.dao.TaskDAO;
import com.svja.todolist.todolistapp.model.Task;
import com.svja.todolist.todolistapp.model.enums.TaskStatus;
import com.svja.todolist.todolistapp.report.ReportFactory;
import com.svja.todolist.todolistapp.report.ReportStrategy;
import com.svja.todolist.todolistapp.report.ReportType;
import com.svja.todolist.todolistapp.session.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class DashboardController implements Initializable {

    // ── Tabla ──────────────────────────────────────────────────────────────
    @FXML private TableView<Task>               taskTable;
    @FXML private TableColumn<Task, String>     colName;
    @FXML private TableColumn<Task, TaskStatus> colStatus;
    @FXML private TableColumn<Task, LocalDate>  colDueDate;
    @FXML private TableColumn<Task, LocalDate>  colCreationDate;
    @FXML private TableColumn<Task, String>     colCategories;

    // ── Formulario lateral ────────────────────────────────────────────────
    @FXML private TextField             txtTaskName;
    @FXML private TextArea              txtTaskDesc;
    @FXML private DatePicker            dpDueDate;
    @FXML private TextField             txtCategories;
    @FXML private ComboBox<TaskStatus>  cmbStatus;

    // ── Botones ───────────────────────────────────────────────────────────
    @FXML private Button btnSave;
    @FXML private Button btnDelete;

    // ── Filtros ───────────────────────────────────────────────────────────
    @FXML private TextField        txtSearch;
    @FXML private ComboBox<String> cmbFilterCategory;

    // ── Sidebar ───────────────────────────────────────────────────────────
    @FXML private Label lblSidebarUser;

    // ── Estado interno ────────────────────────────────────────────────────
    private final TaskDAO              taskDAO      = new TaskDAO();
    private final ObservableList<Task> taskList     = FXCollections.observableArrayList();
    private FilteredList<Task>         filteredData;
    private Task                       selectedTask = null;

    // =========================================================================
    // Inicialización
    // =========================================================================

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Mostrar usuario en sidebar
        String username = UserSession.getInstance().getLoggedUser().getUsername();
        if (lblSidebarUser != null) lblSidebarUser.setText(username);

        configurarColumnas();
        configurarSeleccionTabla();
        configurarComboStatus();
        configurarFiltros();
        loadTasks();
    }

    private void configurarColumnas() {
        colName.setCellValueFactory(
                cellData -> cellData.getValue().nameProperty());
        colStatus.setCellValueFactory(
                cellData -> cellData.getValue().statusProperty());
        colDueDate.setCellValueFactory(
                cellData -> cellData.getValue().dueDateProperty());
        colCreationDate.setCellValueFactory(
                cellData -> cellData.getValue().creationDateProperty());
        colCategories.setCellValueFactory(cellData -> {
            String joined = String.join(", ", cellData.getValue().getCategories());
            return new javafx.beans.property.SimpleStringProperty(joined);
        });
        taskTable.setItems(taskList);
    }

    private void configurarFiltros() {
        filteredData = new FilteredList<>(taskList, p -> true);
        taskTable.setItems(filteredData);
        txtSearch.textProperty().addListener((obs, a, n) -> aplicarFiltro());
        cmbFilterCategory.valueProperty().addListener((obs, a, n) -> aplicarFiltro());
    }

    private void aplicarFiltro() {
        String texto    = txtSearch.getText() != null ? txtSearch.getText().toLowerCase().trim() : "";
        String categoria = cmbFilterCategory.getValue();

        filteredData.setPredicate(tarea -> {
            boolean coincideNombre    = texto.isBlank() || tarea.getName().toLowerCase().contains(texto);
            boolean coincideCategoria = categoria == null || categoria.equals("Todas")
                    || tarea.getCategories().contains(categoria);
            return coincideNombre && coincideCategoria;
        });
    }

    private void configurarSeleccionTabla() {
        taskTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionada) -> {
                    if (seleccionada != null) llenarFormulario(seleccionada);
                });
    }

    private void configurarComboStatus() {
        cmbStatus.setItems(FXCollections.observableArrayList(TaskStatus.values()));
        cmbStatus.setValue(TaskStatus.PENDIENTE);
    }

    // =========================================================================
    // Carga de datos
    // =========================================================================

    private void loadTasks() {
        String userId = UserSession.getInstance().getLoggedUser().getUsername();
        javafx.concurrent.Task<List<Task>> loadOp = taskDAO.getTasksByUser(userId);

        loadOp.setOnSucceeded(e -> {
            taskList.setAll(loadOp.getValue());
            actualizarFiltrosCategorias();
        });
        loadOp.setOnFailed(e -> mostrarError(
                "Error al cargar tareas",
                "No se pudieron obtener las tareas del servidor.",
                loadOp.getException()));

        new Thread(loadOp).start();
    }

    // =========================================================================
    // Acciones CRUD
    // =========================================================================

    @FXML
    public void handleSaveTask() {
        if (!validarFormulario()) return;

        Task task = (selectedTask != null) ? selectedTask : new Task();
        task.setUserId(UserSession.getInstance().getLoggedUser().getUsername());
        task.setName(txtTaskName.getText().trim());
        task.setDescription(txtTaskDesc.getText().trim());
        task.setStatus(cmbStatus.getValue());
        task.setDueDate(dpDueDate.getValue());

        if (task.getCreationDate() == null) task.setCreationDate(LocalDate.now());

        List<String> categorias = Arrays.stream(txtCategories.getText().split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());
        task.setCategories(categorias);

        boolean esNueva = (selectedTask == null);
        javafx.concurrent.Task<Void> op = esNueva
                ? taskDAO.saveTask(task)
                : taskDAO.updateTask(task);

        op.setOnSucceeded(e -> {
            if (esNueva) taskList.add(task);
            else taskTable.refresh();
            actualizarFiltrosCategorias();
            clearForm();
        });
        op.setOnFailed(e -> mostrarError("Error al guardar",
                "No se pudo guardar la tarea.", op.getException()));

        new Thread(op).start();
    }

    @FXML
    public void handleDeleteTask() {
        Task tarea = taskTable.getSelectionModel().getSelectedItem();
        if (tarea == null) {
            mostrarAviso("Selección requerida", "Selecciona una tarea de la tabla.");
            return;
        }
        if (tarea.getId() == null || tarea.getId().isBlank()) {
            mostrarAviso("Sin ID", "La tarea seleccionada no tiene un ID válido.");
            return;
        }

        javafx.concurrent.Task<Void> deleteOp = taskDAO.deleteTask(tarea.getId());
        deleteOp.setOnSucceeded(e -> {
            taskList.remove(tarea);
            actualizarFiltrosCategorias();
            clearForm();
        });
        deleteOp.setOnFailed(e -> mostrarError("Error al eliminar",
                "No se pudo eliminar la tarea.", deleteOp.getException()));

        new Thread(deleteOp).start();
    }

    @FXML
    public void clearForm() {
        selectedTask = null;
        txtTaskName.clear();
        txtTaskDesc.clear();
        txtCategories.clear();
        dpDueDate.setValue(null);
        cmbStatus.setValue(TaskStatus.PENDIENTE);
        taskTable.getSelectionModel().clearSelection();
        btnDelete.setDisable(true);
    }

    // =========================================================================
    // Navegación
    // =========================================================================

    @FXML
    public void handleLogout() {
        UserSession.getInstance().cleanSession();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/svja/todolist/todolistapp/LoginView.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 400, 450);
            scene.getStylesheets().add(
                    getClass().getResource("/styles.css").toExternalForm());

            Stage stage = (Stage) btnSave.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("ToDo List - Inicio de Sesión");
            stage.setResizable(false);
            stage.centerOnScreen();

        } catch (IOException ex) {
            ex.printStackTrace();
            mostrarError("Error", "No se pudo cargar la pantalla de inicio.", ex);
        }
    }

    @FXML
    public void handleVerEstadisticas() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/svja/todolist/todolistapp/StatisticsView.fxml"));
            Parent root = loader.load();

            StatisticsController ctrl = loader.getController();
            ctrl.setTareas(new ArrayList<>(taskList));

            Scene scene = new Scene(root, 900, 600);
            scene.getStylesheets().add(
                    getClass().getResource("/styles.css").toExternalForm());

            Stage stage = new Stage();
            stage.setTitle("Estadísticas");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // =========================================================================
    // Exportes
    // =========================================================================

    @FXML
    public void handleExportPdf() {
        File reportsDir = new File("src/main/resources/reports");
        reportsDir.mkdirs();
        String username  = UserSession.getInstance().getLoggedUser().getUsername();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File dest = new File(reportsDir, username + "_" + timestamp + "_tareas.pdf");

        ReportStrategy strategy = ReportFactory.getStrategy(ReportType.PDF);
        javafx.concurrent.Task<Void> exportOp = new javafx.concurrent.Task<>() {
            @Override protected Void call() throws Exception {
                strategy.generateReport(new ArrayList<>(taskList), dest);
                return null;
            }
        };
        exportOp.setOnSucceeded(e -> mostrarAviso("Exportación exitosa",
                "Reporte generado en: " + dest.getPath()));
        exportOp.setOnFailed(e -> mostrarError("Error al exportar",
                "No se pudo generar el reporte.", exportOp.getException()));
        new Thread(exportOp).start();
    }

    @FXML
    public void handleExportExcel() {
        String username  = UserSession.getInstance().getLoggedUser().getUsername();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File reportsDir  = new File("src/main/resources/reports");
        reportsDir.mkdirs();
        File dest = new File(reportsDir, username + "_" + timestamp + "_tareas.xlsx");

        ReportStrategy strategy = ReportFactory.getStrategy(ReportType.EXCEL);
        javafx.concurrent.Task<Void> exportOp = new javafx.concurrent.Task<>() {
            @Override protected Void call() throws Exception {
                strategy.generateReport(new ArrayList<>(taskList), dest);
                return null;
            }
        };
        exportOp.setOnSucceeded(e -> mostrarAviso("Exportación exitosa",
                "Reporte generado en: " + dest.getPath()));
        exportOp.setOnFailed(e -> mostrarError("Error al exportar",
                "No se pudo generar el reporte.", exportOp.getException()));
        new Thread(exportOp).start();
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private void llenarFormulario(Task tarea) {
        selectedTask = tarea;
        txtTaskName.setText(tarea.getName());
        txtTaskDesc.setText(tarea.getDescription());
        dpDueDate.setValue(tarea.getDueDate());
        cmbStatus.setValue(tarea.getStatus() != null ? tarea.getStatus() : TaskStatus.PENDIENTE);
        txtCategories.setText(String.join(", ", tarea.getCategories()));
        btnDelete.setDisable(false);
    }

    private void actualizarFiltrosCategorias() {
        List<String> cats = taskList.stream()
                .flatMap(t -> t.getCategories().stream())
                .distinct().sorted()
                .collect(Collectors.toList());
        cats.add(0, "Todas");
        cmbFilterCategory.setItems(FXCollections.observableArrayList(cats));
        cmbFilterCategory.setValue("Todas");
    }

    private boolean validarFormulario() {
        if (txtTaskName.getText() == null || txtTaskName.getText().isBlank()) {
            mostrarAviso("Campo requerido", "El nombre de la tarea no puede estar vacío.");
            return false;
        }
        if (cmbStatus.getValue() == null) {
            mostrarAviso("Campo requerido", "Selecciona un estado para la tarea.");
            return false;
        }
        return true;
    }

    private void mostrarError(String titulo, String mensaje, Throwable ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(mensaje);
        alert.setContentText(ex != null ? ex.getMessage() : "Error desconocido.");
        alert.showAndWait();
        if (ex != null) ex.printStackTrace();
    }

    private void mostrarAviso(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}