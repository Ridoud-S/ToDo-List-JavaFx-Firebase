package com.svja.todolist.todolistapp.controller;

import com.svja.todolist.todolistapp.model.Task;
import com.svja.todolist.todolistapp.model.enums.TaskStatus;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class StatisticsController implements Initializable {

    // =========================================================================
    // Inyecciones FXML
    // =========================================================================

    @FXML private ComboBox<Periodo>  cmbPeriodo;
    @FXML private PieChart           pieEstado;
    @FXML private BarChart<String, Number> barCategorias;

    // =========================================================================
    // Estado interno
    // =========================================================================

    private List<Task> todasLasTareas;

    public enum Periodo {
        SEMANA("Semana"),
        MES("Mes"),
        AÑO("Año");

        private final String label;
        Periodo(String label) { this.label = label; }

        @Override
        public String toString() { return label; }
    }

    // =========================================================================
    // Inicialización
    // =========================================================================

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        cmbPeriodo.setItems(FXCollections.observableArrayList(Periodo.values()));
        cmbPeriodo.setValue(Periodo.MES);

        cmbPeriodo.valueProperty().addListener(
                (obs, anterior, nuevo) -> actualizarGraficas());
    }

    // =========================================================================
    // API pública — llamar desde DashboardController al abrir esta vista
    // =========================================================================

    /**
     * Inyecta la lista de tareas del usuario actual y renderiza las gráficas.
     * Llamar justo después de cargar el FXML:
     * <pre>
     *   StatisticsController ctrl = loader.getController();
     *   ctrl.setTareas(taskList);
     * </pre>
     */
    public void setTareas(List<Task> tareas) {
        this.todasLasTareas = tareas;
        actualizarGraficas();
    }

    // =========================================================================
    // Lógica de actualización
    // =========================================================================

    private void actualizarGraficas() {
        if (todasLasTareas == null) return;

        List<Task> filtradas = filtrarPorPeriodo(todasLasTareas, cmbPeriodo.getValue());

        actualizarPieChart(filtradas);
        actualizarBarChart(filtradas);
    }

    // =========================================================================
    // Filtrado por periodo
    // =========================================================================

    private List<Task> filtrarPorPeriodo(List<Task> tareas, Periodo periodo) {
        LocalDate hoy   = LocalDate.now();
        LocalDate desde = switch (periodo) {
            case SEMANA -> hoy.minusWeeks(1);
            case MES    -> hoy.minusMonths(1);
            case AÑO    -> hoy.minusYears(1);
        };

        return tareas.stream()
                .filter(t -> {
                    LocalDate fecha = t.getCreationDate();
                    return fecha != null && !fecha.isBefore(desde) && !fecha.isAfter(hoy);
                })
                .collect(Collectors.toList());
    }

    // =========================================================================
    // PieChart — Completadas vs Pendientes
    // =========================================================================

    private void actualizarPieChart(List<Task> tareas) {
        Map<TaskStatus, Long> conteo = tareas.stream()
                .filter(t -> t.getStatus() != null)
                .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));

        long completadas = conteo.getOrDefault(TaskStatus.COMPLETADA, 0L);
        long pendientes  = conteo.getOrDefault(TaskStatus.PENDIENTE,  0L);

        pieEstado.setData(FXCollections.observableArrayList(
                new PieChart.Data("Completadas (" + completadas + ")", completadas),
                new PieChart.Data("Pendientes ("  + pendientes  + ")", pendientes)
        ));
    }

    // =========================================================================
    // BarChart — Total por categoría
    // =========================================================================

    private void actualizarBarChart(List<Task> tareas) {
        // Aplanar todas las categorías de todas las tareas y contar por nombre
        Map<String, Long> porCategoria = tareas.stream()
                .flatMap(t -> t.getCategories().stream())
                .filter(cat -> cat != null && !cat.isBlank())
                .collect(Collectors.groupingBy(
                        cat -> cat,
                        Collectors.counting()
                ));

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Tareas");

        porCategoria.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(entry -> serie.getData().add(
                        new XYChart.Data<>(entry.getKey(), entry.getValue())
                ));

        barCategorias.getData().clear();
        barCategorias.getData().add(serie);
    }
}