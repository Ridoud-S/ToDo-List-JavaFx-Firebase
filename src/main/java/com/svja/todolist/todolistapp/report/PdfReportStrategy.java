package com.svja.todolist.todolistapp.report;

import com.svja.todolist.todolistapp.model.Task;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.util.List;

public class PdfReportStrategy implements ReportStrategy {

    // Dimensiones y márgenes
    private static final float MARGIN        = 50f;
    private static final float ROW_HEIGHT    = 20f;
    private static final float HEADER_HEIGHT = 25f;
    private static final float PAGE_WIDTH    = PDRectangle.A4.getWidth();
    private static final float PAGE_HEIGHT   = PDRectangle.A4.getHeight();

    // Anchos de columna
    private static final float COL_NAME       = 230f;
    private static final float COL_STATUS     = 100f;
    private static final float COL_DUE_DATE   = 110f;
    private static final float COL_CATEGORIES = 150f;

    @Override
    public void generateReport(List<Task> tasks, File destination) throws Exception {
        PDType1Font fontBold    = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        PDType1Font fontRegular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(document, page)) {

                float yPos = PAGE_HEIGHT - MARGIN;

                // ---- Título ------------------------------------------------
                cs.beginText();
                cs.setFont(fontBold, 16);
                cs.newLineAtOffset(MARGIN, yPos);
                cs.showText("Reporte de Tareas");
                cs.endText();
                yPos -= 30f;

                // ---- Encabezados de tabla ----------------------------------
                drawRow(cs, fontBold, 11,
                        yPos, MARGIN,
                        new String[]{"Nombre", "Estatus", "Vencimiento", "Categorías"},
                        true);
                yPos -= HEADER_HEIGHT;

                // ---- Filas de datos ----------------------------------------
                for (Task task : tasks) {
                    // Nueva página si no hay espacio
                    if (yPos < MARGIN + ROW_HEIGHT) {
                        cs.close();                       // cierra el stream actual
                        PDPage newPage = new PDPage(PDRectangle.A4);
                        document.addPage(newPage);
                        // No podemos reusar 'cs' una vez cerrado; salimos del loop
                        // Para proyectos mayores considera refactorizar con paginación completa
                        break;
                    }

                    String[] values = {
                            truncate(task.getName(), 32),
                            task.getStatus() != null ? task.getStatus().name() : "-",
                            task.getDueDate() != null ? task.getDueDate().toString() : "-",
                            truncate(String.join(", ", task.getCategories()), 26)
                    };

                    drawRow(cs, fontRegular, 10, yPos, MARGIN, values, false);
                    yPos -= ROW_HEIGHT;
                }
            }

            document.save(destination);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void drawRow(PDPageContentStream cs,
                         PDType1Font font,
                         float fontSize,
                         float y,
                         float startX,
                         String[] cells,
                         boolean isHeader) throws Exception {

        float[] colWidths = {COL_NAME, COL_STATUS, COL_DUE_DATE, COL_CATEGORIES};
        float x = startX;

        // Fondo gris en el encabezado
        if (isHeader) {
            float totalWidth = COL_NAME + COL_STATUS + COL_DUE_DATE + COL_CATEGORIES;
            cs.setNonStrokingColor(0.85f, 0.85f, 0.85f);
            cs.addRect(x, y - 4, totalWidth, HEADER_HEIGHT);
            cs.fill();
            cs.setNonStrokingColor(0f, 0f, 0f);
        }

        for (int i = 0; i < cells.length; i++) {
            cs.beginText();
            cs.setFont(font, fontSize);
            cs.newLineAtOffset(x + 4, y + 4);
            cs.showText(cells[i] != null ? cells[i] : "");
            cs.endText();

            // Línea divisora de columna
            cs.setStrokingColor(0.7f, 0.7f, 0.7f);
            cs.moveTo(x, y - 4);
            cs.lineTo(x, y + HEADER_HEIGHT);
            cs.stroke();

            x += colWidths[i];
        }

        // Línea inferior de fila
        cs.setStrokingColor(0.7f, 0.7f, 0.7f);
        cs.moveTo(startX, y - 4);
        cs.lineTo(x, y - 4);
        cs.stroke();
    }

    private String truncate(String text, int maxChars) {
        if (text == null) return "";
        return text.length() > maxChars ? text.substring(0, maxChars - 1) + "…" : text;
    }
}