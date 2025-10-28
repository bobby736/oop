// Patient_Report_Panel.java
// Read-only patient report and print/export buttons (simple print via Printing API).
package Main;
import javax.swing.*;
import java.awt.*;
import java.awt.print.PrinterException;

public class Patient_Report_Panel extends JPanel {

    private Patient patient;

    public Patient_Report_Panel(Patient p) {
        this.patient = p;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        JPanel content = new JPanel(new GridLayout(0, 2));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.setBackground(UiTheme.PANEL_BG);

        content.add(new JLabel("Patient ID:"));
        content.add(new JLabel(String.valueOf(p.patientId)));
        content.add(new JLabel("Name:"));
        content.add(new JLabel(p.name));
        content.add(new JLabel("Sex:"));
        content.add(new JLabel(p.sex));
        content.add(new JLabel("DOB:"));
        content.add(new JLabel(p.dateOfBirth));
        content.add(new JLabel("Contact:"));
        content.add(new JLabel(p.contactNumber));
        content.add(new JLabel("Email:"));
        content.add(new JLabel(p.email));
        content.add(new JLabel("Blood Type:"));
        content.add(new JLabel(p.bloodType));
        content.add(new JLabel("Allergies:"));
        content.add(new JLabel(p.allergies));
        content.add(new JLabel("Existing Conditions:"));
        content.add(new JLabel(p.existingConditions));

        add(content, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnPrint = new JButton("Print");
        btnPrint.addActionListener(e -> {
            try {
                boolean ok = content.print();
                if (!ok) {
                    JOptionPane.showMessageDialog(this, "Print cancelled or no printer.");
                }
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Print failed: " + ex.getMessage());
            }
        });
        JButton btnExport = new JButton("Export PDF");
        btnExport.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Export not implemented in demo. Use iTextPDF for real export.");
        });
        bottom.add(btnPrint);
        bottom.add(btnExport);
        add(bottom, BorderLayout.SOUTH);
    }
}
