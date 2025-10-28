package Main;

// Technician_Dashboard_Welcome_Panel.java
// Technician dashboard welcome panel: status summary list + pie chart.

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

public class Technician_Dashboard_Welcome_Panel extends JPanel {

    public Technician_Dashboard_Welcome_Panel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        JLabel title = new JLabel("Technician Dashboard", SwingConstants.LEFT);
        title.setFont(UiTheme.HEADER_FONT.deriveFont(22f));
        title.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        add(title, BorderLayout.NORTH);

        JPanel main = new JPanel(new GridLayout(1, 2, 12, 0));
        main.setOpaque(false);
        main.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(Color.WHITE);
        left.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JLabel summaryHint = new JLabel("<html><b>Test Status Summary</b><br><br>Click status below to view list:</html>");
        summaryHint.setFont(UiTheme.NORMAL_FONT);
        left.add(summaryHint);
        left.add(Box.createRigidArea(new Dimension(0, 10)));

        int pending = 0, completed = 0, verified = 0;
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement()) {
            try (ResultSet rs = s.executeQuery("SELECT status, COUNT(*) AS c FROM tests GROUP BY status")) {
                while (rs.next()) {
                    String status = rs.getString("status");
                    int cnt = rs.getInt("c");
                    if ("Pending".equalsIgnoreCase(status)) {
                        pending = cnt;
                    } else if ("Completed".equalsIgnoreCase(status)) {
                        completed = cnt;
                    } else if ("Verified".equalsIgnoreCase(status)) {
                        verified = cnt;
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JButton b1 = new JButton("Pending Tests: " + pending);
        b1.setAlignmentX(Component.LEFT_ALIGNMENT);
        b1.setForeground(UiTheme.PRIMARY.darker());
        b1.setBorderPainted(false);
        b1.setContentAreaFilled(false);
        left.add(Box.createRigidArea(new Dimension(0, 8)));
        left.add(b1);

        JButton b2 = new JButton("Completed Tests: " + completed);
        b2.setAlignmentX(Component.LEFT_ALIGNMENT);
        b2.setForeground(UiTheme.PRIMARY.darker());
        b2.setBorderPainted(false);
        b2.setContentAreaFilled(false);
        left.add(Box.createRigidArea(new Dimension(0, 8)));
        left.add(b2);

        JButton b3 = new JButton("Verified Tests: " + verified);
        b3.setAlignmentX(Component.LEFT_ALIGNMENT);
        b3.setForeground(UiTheme.PRIMARY.darker());
        b3.setBorderPainted(false);
        b3.setContentAreaFilled(false);
        left.add(Box.createRigidArea(new Dimension(0, 8)));
        left.add(b3);

        // Right: pie chart with same data
        DefaultPieDataset ds = new DefaultPieDataset();
        ds.setValue("Pending", Math.max(1, pending));
        ds.setValue("Completed", Math.max(1, completed));
        ds.setValue("Verified", Math.max(1, verified));
        JFreeChart chart = ChartFactory.createPieChart("Status Distribution", ds, true, true, false);
        ChartPanel cp = new ChartPanel(chart);

        main.add(left);
        main.add(cp);
        add(main, BorderLayout.CENTER);

        JLabel footer = new JLabel("Loaded.", SwingConstants.LEFT);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        add(footer, BorderLayout.SOUTH);
    }
}
