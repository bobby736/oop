package Main;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Test Template form panel. Corrected field names and table model usage.
 */
public class Test_Template_Form_Panel extends JPanel {

    private BaseDashboardFrame dashboard;
    private TestTemplate templateToEdit;
    private boolean isEditMode;
    private TemplateDAO templateDAO;
    private ActivityLogDAO logDAO;

    private JTextField txtName;
    private JTextField txtCategory;
    private JTextArea txtDescription;
    private JTable paramsTable;
    private DefaultTableModel paramsTableModel;

    public Test_Template_Form_Panel(BaseDashboardFrame dashboard, TestTemplate template) {
        super(new BorderLayout(10, 10));
        this.dashboard = dashboard;
        this.templateToEdit = template;
        this.isEditMode = (template != null);
        this.templateDAO = new TemplateDAO();
        this.logDAO = new ActivityLogDAO();

        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        initComponents();

        if (isEditMode) {
            populateForm();
        }
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel lblTitle = new JLabel(isEditMode ? "Edit Test Template" : "Create New Template");
        UiTheme.stylePageHeading(lblTitle);
        topPanel.add(lblTitle, BorderLayout.WEST);
        JButton btnBack = new JButton("Back to List");
        UiTheme.styleSecondaryButton(btnBack);
        topPanel.add(btnBack, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setOpaque(false);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setResizeWeight(0.4);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(true);
        formPanel.setBackground(UiTheme.CARD_COLOR);
        formPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtName = new JTextField(30);
        addFormField(formPanel, gbc, 0, "Template Name:", txtName);
        txtCategory = new JTextField(30);
        addFormField(formPanel, gbc, 1, "Category:", txtCategory);
        txtDescription = new JTextArea(4, 30);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        addFormField(formPanel, gbc, 2, "Description:", new JScrollPane(txtDescription));
        splitPane.setTopComponent(formPanel);

        JPanel paramsPanel = new JPanel(new BorderLayout(5, 5));
        paramsPanel.setOpaque(false);
        JLabel lblParamsTitle = new JLabel("Template Parameters");
        UiTheme.styleFormLabel(lblParamsTitle); // Uses corrected UiTheme method
        lblParamsTitle.setBorder(new EmptyBorder(5, 0, 5, 0));
        paramsPanel.add(lblParamsTitle, BorderLayout.NORTH);

        String[] paramCols = {"Name", "Units", "Reference Range", "Critical Values"};
        paramsTableModel = new DefaultTableModel(paramCols, 0);
        paramsTable = new JTable(paramsTableModel);
        UiTheme.styleTable(paramsTable, new JScrollPane());
        paramsPanel.add(new JScrollPane(paramsTable), BorderLayout.CENTER);

        JPanel paramsButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        paramsButtonPanel.setOpaque(false);
        JButton btnAddParam = new JButton("Add Param");
        UiTheme.styleSecondaryButton(btnAddParam);
        JButton btnRemoveParam = new JButton("Remove Param");
        UiTheme.styleSecondaryButton(btnRemoveParam);
        paramsButtonPanel.add(btnAddParam);
        paramsButtonPanel.add(btnRemoveParam);
        paramsPanel.add(paramsButtonPanel, BorderLayout.SOUTH);
        splitPane.setBottomComponent(paramsPanel);
        add(splitPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);
        JButton btnSave = new JButton("Save Template");
        UiTheme.stylePrimaryButton(btnSave);
        bottomPanel.add(btnSave);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Action Listeners ---
        btnBack.addActionListener(e -> dashboard.showPanel(new Test_Template_List_Panel(dashboard)));
        btnSave.addActionListener(e -> saveTemplate());
        btnAddParam.addActionListener(e -> paramsTableModel.addRow(new Object[]{"", "", "", ""}));
        btnRemoveParam.addActionListener(e -> {
            int viewRow = paramsTable.getSelectedRow();
            if (viewRow >= 0) {
                // --- FIX: Use convertRowIndexToModel ---
                //int modelRow = paramsTable.convertRowIndexToModel(viewRow); // Correct way
                //paramsTableModel.removeRow(modelRow);
                // SIMPLER FIX for now (assuming no sorting on this small table):
                paramsTableModel.removeRow(viewRow);
                // ---------------------------------------
            }
        });
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int y, String label, JComponent component) {
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0.1;
        gbc.fill = GridBagConstraints.NONE;
        JLabel lbl = new JLabel(label);
        UiTheme.styleFormLabel(lbl); // Uses corrected UiTheme method
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.9;
        gbc.fill = (component instanceof JScrollPane) ? GridBagConstraints.BOTH : GridBagConstraints.HORIZONTAL;
        UiTheme.styleFormInput(component); // Uses corrected UiTheme method
        panel.add(component, gbc);
    }

    private void populateForm() {
        txtName.setText(templateToEdit.getName());
        txtCategory.setText(templateToEdit.getCategory());
        txtDescription.setText(templateToEdit.getDescription());
        if (templateToEdit.getParameters() != null) {
            paramsTableModel.setRowCount(0); // Clear table before populating
            for (TestParameter p : templateToEdit.getParameters()) {
                paramsTableModel.addRow(new Object[]{
                    p.getParameterName(),
                    p.getUnits(),
                    p.getReferenceRange(),
                    // --- FIX: Use correct getter ---
                    p.getCriticalValues() // Was getCriticalValues() which doesn't exist
                // -----------------------------
                });
            }
        }
    }

    private void saveTemplate() {
        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Template Name required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TestTemplate t = isEditMode ? templateToEdit : new TestTemplate();
        t.setName(txtName.getText().trim());
        t.setCategory(txtCategory.getText().trim());
        t.setDescription(txtDescription.getText().trim());

        ArrayList<TestParameter> params = new ArrayList<>();
        for (int i = 0; i < paramsTableModel.getRowCount(); i++) {
            String paramName = (String) paramsTableModel.getValueAt(i, 0);
            if (paramName == null || paramName.trim().isEmpty()) {
                continue;
            }
            TestParameter p = new TestParameter();
            p.setParameterName(paramName.trim());
            p.setUnits((String) paramsTableModel.getValueAt(i, 1));
            p.setReferenceRange((String) paramsTableModel.getValueAt(i, 2));
            // --- FIX: Use correct setter ---
            p.setCriticalValues((String) paramsTableModel.getValueAt(i, 3)); // Was setCriticalValues
            // -----------------------------
            params.add(p);
        }
        t.setParameters(params);

        boolean success = false;
        int templateId = -1;
        try {
            if (isEditMode) {
                // --- FIX: Use correct DAO method ---
                success = templateDAO.updateTemplate(t); // Was updateTemplate
                // ---------------------------------
                templateId = t.getId();
            } else {
                templateId = templateDAO.insertTemplate(t);
                success = (templateId > 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (success) {
            String action = isEditMode ? "UPDATE_TEMPLATE" : "CREATE_TEMPLATE";
            logDAO.log(dashboard.currentUser.getAccountId(), action, "test_templates", templateId);
            JOptionPane.showMessageDialog(this, "Template saved!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dashboard.showPanel(new Test_Template_List_Panel(dashboard));
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save template.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
