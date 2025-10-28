// Test_Record_List_Panel.java
package Main;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class Test_Record_List_Panel extends JPanel {

    private DefaultTableModel model;
    private JTable table;
    private JTextField txtSearch;
    private JComboBox<String> cmbStatus;

    public Test_Record_List_Panel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(UiTheme.BG);
        txtSearch = new JTextField(18);
        cmbStatus = new JComboBox<>(new String[]{"", "Pending", "Completed", "Verified"});
        JButton btnSearch = new JButton("Search");
        btnSearch.addActionListener(e -> load());
        JButton btnAdd = new JButton("Add");
        btnAdd.addActionListener(e -> openForm(null));
        top.add(new JLabel("Search:"));
        top.add(txtSearch);
        top.add(new JLabel("Status:"));
        top.add(cmbStatus);
        top.add(btnSearch);
        top.add(btnAdd);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"Test ID", "Patient ID", "Test Name", "Category", "Status", "Date", "Technician"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEdit = new JButton("Edit");
        btnEdit.addActionListener(e -> editSelected());
        JButton btnDelete = new JButton("Delete");
        btnDelete.addActionListener(e -> deleteSelected());
        JButton btnView = new JButton("View");
        btnView.addActionListener(e -> viewSelected());
        bottom.add(btnEdit);
        bottom.add(btnDelete);
        bottom.add(btnView);
        add(bottom, BorderLayout.SOUTH);

        load();
    }

    public void load() {
        model.setRowCount(0);
        List<TestRecord> list = TestRecordDAO.listAll((String) cmbStatus.getSelectedItem(), txtSearch.getText().trim());
        for (TestRecord tr : list) {
            model.addRow(new Object[]{tr.testId, tr.patientId, tr.testName, tr.category, tr.status, tr.dateConducted, tr.technician});
        }
    }

    private void openForm(TestRecord t) {
        Test_Record_Form_Panel f = new Test_Record_Form_Panel(t, this::load);
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), t == null ? "Add Test" : "Edit Test", true);
        d.getContentPane().add(f);
        d.pack();
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    private void editSelected() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a test");
            return;
        }
        int id = (int) model.getValueAt(r, 0);
        TestRecord t = TestRecordDAO.findById(id);
        openForm(t);
    }

    private void deleteSelected() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select test");
            return;
        }
        int id = (int) model.getValueAt(r, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete selected test?") == JOptionPane.YES_OPTION) {
            TestRecordDAO.delete(id);
            load();
        }
    }

    private void viewSelected() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a test.");
            return;
        }
        int id = (int) model.getValueAt(r, 0);
        TestRecord t = TestRecordDAO.findById(id);
        JOptionPane.showMessageDialog(this, "Test details:\nTest ID: " + t.testId + "\nPatient ID: " + t.patientId + "\nTest: " + t.testName + "\nStatus: " + t.status);
    }
}
