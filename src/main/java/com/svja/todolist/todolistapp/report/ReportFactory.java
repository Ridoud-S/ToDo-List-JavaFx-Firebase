package com.svja.todolist.todolistapp.report;

public class ReportFactory {

    private ReportFactory() {
        // Clase utilitaria — no instanciable
    }

    /**
     * Devuelve la estrategia de reporte correspondiente al tipo solicitado.
     *
     * @param type {@link ReportType#PDF} o {@link ReportType#EXCEL}
     * @return instancia de {@link ReportStrategy} lista para usar
     * @throws IllegalArgumentException si el tipo no está soportado
     */
    public static ReportStrategy getStrategy(ReportType type) {
        return switch (type) {
            case PDF   -> new PdfReportStrategy();
            case EXCEL -> new ExcelReportStrategy();
        };
    }
}