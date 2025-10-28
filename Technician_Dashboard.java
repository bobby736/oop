// Technician_Dashboard.java
// Updated to include technician welcome panel and show dashboard by default.
package Main;

import javax.swing.*;

public class Technician_Dashboard extends BaseDashboardFrame {

    private Technician_Dashboard_Welcome_Panel welcomePanel = new Technician_Dashboard_Welcome_Panel();
    private Patient_List_Panel patientListPanel = new Patient_List_Panel();
    private Test_Record_List_Panel testListPanel = new Test_Record_List_Panel();
    private ProfilePanel profilePanel = new ProfilePanel();

    public Technician_Dashboard() {
        super("Technician Dashboard - LabLink");
        buildMenu();
        buildCards();
        setUserLabel(Session.getCurrentUser().fullName + " (" + Session.getCurrentUser().role + ")");
        show("dashboard");
    }

    private void buildMenu() {
        addMenuButton("Dashboard", () -> show("dashboard"));
        addMenuButton("Patient Management", () -> show("patients"));
        addMenuButton("Test Records", () -> show("tests"));
        addMenuButton("Profile", () -> show("profile"));
        addMenuButton("Logout", () -> {
            Session.clear();
            dispose();
            SwingUtilities.invokeLater(() -> new Sign_In().centerAndShow());
        });
    }

    private void buildCards() {
        cardPanel.add(welcomePanel, "dashboard");
        cardPanel.add(patientListPanel, "patients");
        cardPanel.add(testListPanel, "tests");
        cardPanel.add(profilePanel, "profile");
    }

    private void show(String id) {
        cards.show(cardPanel, id);
    }
}
