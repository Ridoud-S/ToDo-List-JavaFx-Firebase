package com.svja.todolist.todolistapp.report;

import com.svja.todolist.todolistapp.model.Task;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

public class ExcelReportStrategy implements ReportStrategy {

    private static final String[] HEADERS = {
            "ID", "Nombre", "Descripción", "Estatus",
            "Vencimiento", "Fecha de Creación", "Categorías"
    };

    @Override
    public void generateReport(List<Task> tasks, File destination) throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Tareas");

            // ---- Estilo de encabezado --------------------------------------
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // ---- Estilo de celda de dato -----------------------------------
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // ---- Fila de encabezados ---------------------------------------
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            // ---- Filas de datos --------------------------------------------
            int rowIndex = 1;
            for (Task task : tasks) {
                Row row = sheet.createRow(rowIndex++);

                createCell(row, 0, task.getId(),         dataStyle);
                createCell(row, 1, task.getName(),       dataStyle);
                createCell(row, 2, task.getDescription(), dataStyle);
                createCell(row, 3,
                        task.getStatus() != null ? task.getStatus().name() : "-",
                        dataStyle);
                createCell(row, 4,
                        task.getDueDate() != null ? task.getDueDate().toString() : "-",
                        dataStyle);
                createCell(row, 5,
                        task.getCreationDate() != null ? task.getCreationDate().toString() : "-",
                        dataStyle);
                createCell(row, 6,
                        String.join(", ", task.getCategories()),
                        dataStyle);
            }

            // ---- Auto-ajuste de columnas -----------------------------------
            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // ---- Escritura al archivo --------------------------------------
            try (FileOutputStream fos = new FileOutputStream(destination)) {
                workbook.write(fos);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private void createCell(Row row, int colIndex, String value, CellStyle style) {
        Cell cell = row.createCell(colIndex);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }
}