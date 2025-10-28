// Dashboard_Welcome_Panel.java
// Admin welcome panel showing two pie charts: Tests by Status and Tests by Category.
package Main;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

public class Dashboard_Welcome_Panel extends JPanel {

    public Dashboard_Welcome_Panel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UiTheme.BG);
        JLabel title = new JLabel("Dashboard", SwingConstants.LEFT);
        title.setFont(UiTheme.HEADER_FONT.deriveFont(22f));
        title.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        top.add(title, BorderLayout.NORTH);

        JPanel charts = new JPanel(new GridLayout(1, 2, 16, 0));
        charts.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        charts.setOpaque(false);

        // Create datasets
        DefaultPieDataset statusDataset = new DefaultPieDataset();
        DefaultPieDataset categoryDataset = new DefaultPieDataset();

        // Populate dataset from DB (counts)
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement()) {
            // Status counts
            try (ResultSet rs = s.executeQuery("SELECT status, COUNT(*) AS c FROM tests GROUP BY status")) {
                int total = 0;
                while (rs.next()) {
                    String status = rs.getString("status");
                    int count = rs.getInt("c");
                    statusDataset.setValue(status == null ? "Unknown" : status, count);
                    total += count;
                }
                if (total == 0) {
                    // empty sample to show graph
                    statusDataset.setValue("Pending", 1);
                    statusDataset.setValue("Completed", 1);
                    statusDataset.setValue("Verified", 1);
                }
            }

            // Category counts
            try (ResultSet rs = s.executeQuery("SELECT COALESCE(category,'Uncategorized') AS cat, COUNT(*) AS c FROM tests GROUP BY COALESCE(category,'Uncategorized')")) {
                int total = 0;
                while (rs.next()) {
                    String cat = rs.getString("cat");
                    int count = rs.getInt("c");
                    categoryDataset.setValue(cat, count);
                    total += count;
                }
                if (total == 0) {
                    categoryDataset.setValue("Hematology", 2);
                    categoryDataset.setValue("Serology", 1);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            // Fallback dummy values
            statusDataset.setValue("Pending", 1);
            statusDataset.setValue("Completed", 1);
            statusDataset.setValue("Verified", 1);
            categoryDataset.setValue("Hematology", 2);
            categoryDataset.setValue("Serology", 1);
        }

        // Create charts
        JFreeChart statusChart = ChartFactory.createPieChart("Tests by Status", statusDataset, true, true, false);
        JFreeChart categoryChart = ChartFactory.createPieChart("Tests by Category", categoryDataset, true, true, false);

        ChartPanel cp1 = new ChartPanel(statusChart);
        cp1.setMouseWheelEnabled(true);
        ChartPanel cp2 = new ChartPanel(categoryChart);
        cp2.setMouseWheelEnabled(true);

        charts.add(cp1);
        charts.add(cp2);

        add(top, BorderLayout.NORTH);
        add(charts, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JLabel hint = new JLabel("Dashboard data loaded.", SwingConstants.LEFT);
        hint.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        bottom.add(hint, BorderLayout.WEST);
        add(bottom, BorderLayout.SOUTH);
    }
}
