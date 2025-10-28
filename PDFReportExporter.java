// PDFReportExporter.java
// Minimal patient test report PDF exporter using iText 5.
// Requires itextpdf-5.x on classpath. Produces a simple one-page PDF with patient details.
//
// Example usage:
//   PDFReportExporter.exportPatientReport(patient, "data/reports/report-123.pdf");
//
// Note: This implementation is intentionally simple and dependency-light.
package Main;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;

public class PDFReportExporter {

    public static void exportPatientReport(Patient p, String outputPath) throws Exception {
        Document doc = new Document(PageSize.A4, 36, 36, 54, 36);
        try (FileOutputStream fos = new FileOutputStream(outputPath)) {
            PdfWriter writer = PdfWriter.getInstance(doc, fos);
            doc.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
            Paragraph title = new Paragraph("Patient Test Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(12f);
            doc.add(title);

            // Add logo if available
            try {
                java.io.File logo = new java.io.File("data/logo.png");
                if (logo.exists()) {
                    Image img = Image.getInstance(logo.getAbsolutePath());
                    img.scaleToFit(120, 120);
                    img.setAlignment(Element.ALIGN_CENTER);
                    doc.add(img);
                }
            } catch (Exception ignore) {
            }

            // Patient info table
            PdfPTable table = new PdfPTable(2);
            table.setWidths(new int[]{3, 7});
            table.setWidthPercentage(100);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
            Font valFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);

            PdfPCell leftCell = new PdfPCell(new Phrase("Patient Information", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE)));
            leftCell.setColspan(2);
            leftCell.setBackgroundColor(new BaseColor(54, 249, 159));
            leftCell.setPadding(8f);
            leftCell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(leftCell);

            addRow(table, "Patient ID", String.valueOf(p.patientId), labelFont, valFont);
            addRow(table, "Full Name", safe(p.name), labelFont, valFont);
            addRow(table, "Sex", safe(p.sex), labelFont, valFont);
            addRow(table, "Date of Birth", safe(p.dateOfBirth), labelFont, valFont);
            addRow(table, "Contact", safe(p.contactNumber), labelFont, valFont);
            addRow(table, "Email", safe(p.email), labelFont, valFont);
            addRow(table, "Blood Type", safe(p.bloodType), labelFont, valFont);
            addRow(table, "Allergies", safe(p.allergies), labelFont, valFont);
            addRow(table, "Existing Conditions", safe(p.existingConditions), labelFont, valFont);

            doc.add(table);

            // Footer
            Paragraph footer = new Paragraph("Generated: " + java.time.LocalDateTime.now().toString(), FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY));
            footer.setAlignment(Element.ALIGN_RIGHT);
            footer.setSpacingBefore(16f);
            doc.add(footer);

            doc.close();
            writer.close();
        }
    }

    private static void addRow(PdfPTable table, String label, String value, Font labelFont, Font valFont) {
        PdfPCell l = new PdfPCell(new Phrase(label, labelFont));
        l.setBackgroundColor(new BaseColor(39, 222, 138));
        l.setPadding(6f);
        l.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(l);

        PdfPCell v = new PdfPCell(new Phrase(value == null ? "" : value, valFont));
        v.setPadding(6f);
        table.addCell(v);
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
