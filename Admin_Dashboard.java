// Admin_Dashboard.java
// Updated to include the dashboard welcome panel and show it by default.

package Main;

import javax.swing.*;

public class Admin_Dashboard extends BaseDashboardFrame {

    private Dashboard_Welcome_Panel welcomePanel = new Dashboard_Welcome_Panel();
    private Account_List_Panel accountListPanel = new Account_List_Panel();
    private Patient_List_Panel patientListPanel = new Patient_List_Panel();
    private Test_Record_List_Panel testListPanel = new Test_Record_List_Panel();
    private Activity_Log_Panel activityLogPanel = new Activity_Log_Panel();
    private ProfilePanel profilePanel = new ProfilePanel();

    public Admin_Dashboard() {
        super("Admin Dashboard - LabLink");
        buildMenu();
        buildCards();
        setUserLabel(Session.getCurrentUser().fullName + " (" + Session.getCurrentUser().role + ")");
        // show dashboard by default
        show("dashboard");
    }

    private void buildMenu() {
        addMenuButton("Dashboard", () -> show("dashboard"));
        addMenuButton("Account Management", () -> show("accounts"));
        addMenuButton("Patient Management", () -> show("patients"));
        addMenuButton("Test Records", () -> show("tests"));
        addMenuButton("Activity Log", () -> show("log"));
        addMenuButton("Profile", () -> show("profile"));
        addMenuButton("Logout", () -> {
            Session.clear();
            dispose();
            SwingUtilities.invokeLater(() -> new Sign_In().centerAndShow());
        });
    }

    private void buildCards() {
        cardPanel.add(welcomePanel, "dashboard");
        cardPanel.add(accountListPanel, "accounts");
        cardPanel.add(patientListPanel, "patients");
        cardPanel.add(testListPanel, "tests");
        cardPanel.add(activityLogPanel, "log");
        cardPanel.add(profilePanel, "profile");
    }

    private void show(String id) {
        cards.show(cardPanel, id);
    }
}
