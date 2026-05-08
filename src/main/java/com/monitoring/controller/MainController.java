package com.monitoring.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign2.MaterialDesignV;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.kordamp.ikonli.materialdesign2.MaterialDesignB;
import org.kordamp.ikonli.materialdesign2.MaterialDesignT;
import org.kordamp.ikonli.materialdesign2.MaterialDesignL;
import org.kordamp.ikonli.materialdesign2.MaterialDesignG;

import java.util.HashMap;
import java.util.Map;

public class MainController {

    @FXML private BorderPane mainContainer;
    @FXML private StackPane contentArea;
    @FXML private VBox sidebar;
    @FXML private Label sidebarTitle;
    @FXML private Button btnDashboard;
    @FXML private Button btnTasks;
    @FXML private Button btnObjectives;
    @FXML private Button btnSessions;
    @FXML private Button btnSchedule;
    @FXML private Button btnNotifications;
    @FXML private Button btnRealizations;
    @FXML private Button btnRules;
    @FXML private Button btnSettings;
    @FXML private Button btnWelcome;

    private static MainController instance;
    private Button activeButton;
    private boolean sidebarCollapsed = false;
    public static boolean isLoggedIn = false;
    private final Map<Button, String> buttonTexts = new HashMap<>();

    public static MainController getInstance() {
        return instance;
    }

    @FXML
    public void initialize() {
        try {
            instance = this;
            
            // Safety check for injected fields
            if (btnDashboard == null || btnTasks == null || btnObjectives == null || 
                btnSessions == null || btnSchedule == null || btnSettings == null || btnWelcome == null) {
                System.err.println("CRITICAL: Some MainController fields were not injected!");
            }

            setupIcons();
            
            // Store text for restoration
            if (btnDashboard != null) buttonTexts.put(btnDashboard, "Dashboard");
            if (btnTasks != null) buttonTexts.put(btnTasks, "Tâches");
            if (btnObjectives != null) buttonTexts.put(btnObjectives, "Objectifs");
            if (btnSessions != null) buttonTexts.put(btnSessions, "Sessions");
            if (btnSchedule != null) buttonTexts.put(btnSchedule, "Emploi du temps");
            if (btnNotifications != null) buttonTexts.put(btnNotifications, "Notifications");
            if (btnRealizations != null) buttonTexts.put(btnRealizations, "Réalisations");
            if (btnRules != null) buttonTexts.put(btnRules, "Règles");
            if (btnSettings != null) buttonTexts.put(btnSettings, "Paramètres");
            if (btnWelcome != null) buttonTexts.put(btnWelcome, "Déconnexion");

            if (isLoggedIn) {
                showDashboard();
                isLoggedIn = false;
            } else {
                loadView("Welcome.fxml");
                setSidebarVisible(false);
            }
        } catch (Exception e) {
            System.err.println("CRITICAL: Error in MainController.initialize()");
            e.printStackTrace();
        }
    }

    private void setupIcons() {
        if (btnDashboard != null) setIcon(btnDashboard, MaterialDesignV.VIEW_DASHBOARD, "Dashboard");
        if (btnTasks != null) setIcon(btnTasks, MaterialDesignC.CHECKBOX_MARKED_OUTLINE, "Tâches");
        if (btnObjectives != null) setIcon(btnObjectives, MaterialDesignB.BULLSEYE_ARROW, "Objectifs");
        if (btnSessions != null) setIcon(btnSessions, MaterialDesignT.TIMER_OUTLINE, "Sessions");
        if (btnSchedule != null) setIcon(btnSchedule, MaterialDesignC.CALENDAR, "Emploi du temps");
        if (btnNotifications != null) setIcon(btnNotifications, MaterialDesignB.BELL_OUTLINE, "Notifications");
        if (btnRealizations != null) setIcon(btnRealizations, MaterialDesignT.TROPHY_OUTLINE, "Réalisations");
        if (btnRules != null) setIcon(btnRules, MaterialDesignG.GAVEL, "Règles");
        if (btnSettings != null) setIcon(btnSettings, MaterialDesignC.COG_OUTLINE, "Paramètres");
        if (btnWelcome != null) setIcon(btnWelcome, MaterialDesignL.LOGOUT, "Déconnexion");
    }

    private void setIcon(Button btn, org.kordamp.ikonli.Ikon ikon, String text) {
        FontIcon icon = new FontIcon(ikon);
        icon.setIconSize(20);
        icon.setIconColor(javafx.scene.paint.Color.web("#BBDEFB"));
        btn.setGraphic(icon);
        btn.setText(text);
    }

    @FXML
    public void toggleSidebar() {
        sidebarCollapsed = !sidebarCollapsed;
        if (sidebarCollapsed) {
            sidebar.getStyleClass().add("sidebar-collapsed");
            sidebarTitle.setVisible(false);
            sidebarTitle.setManaged(false);
            btnDashboard.setText("");
            btnTasks.setText("");
            btnObjectives.setText("");
            btnSessions.setText("");
            btnSchedule.setText("");
            btnNotifications.setText("");
            btnRealizations.setText("");
            btnRules.setText("");
            btnSettings.setText("");
            btnWelcome.setText("");
        } else {
            sidebar.getStyleClass().remove("sidebar-collapsed");
            sidebarTitle.setVisible(true);
            sidebarTitle.setManaged(true);
            btnDashboard.setText(buttonTexts.get(btnDashboard));
            btnTasks.setText(buttonTexts.get(btnTasks));
            btnObjectives.setText(buttonTexts.get(btnObjectives));
            btnSessions.setText(buttonTexts.get(btnSessions));
            btnSchedule.setText(buttonTexts.get(btnSchedule));
            btnNotifications.setText(buttonTexts.get(btnNotifications));
            btnSettings.setText(buttonTexts.get(btnSettings));
            btnWelcome.setText(buttonTexts.get(btnWelcome));
        }
    }

    private void setActiveButton(Button btn) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("sidebar-btn-active");
        }
        activeButton = btn;
        if (btn != null) {
            btn.getStyleClass().add("sidebar-btn-active");
        }
    }

    @FXML public Object showDashboard() { setActiveButton(btnDashboard); return loadView("Dashboard.fxml"); }
    @FXML public Object showTodoList() { setActiveButton(btnTasks); return loadView("TodoList.fxml"); }
    @FXML public Object showSessions() { setActiveButton(btnSessions); return loadView("Sessions.fxml"); }
    @FXML public Object showObjectives() { setActiveButton(btnObjectives); return loadView("Objectives.fxml"); }
    @FXML public Object showSchedule() { setActiveButton(btnSchedule); return loadView("Schedule.fxml"); }
    @FXML public Object showNotifications() { setActiveButton(btnNotifications); return loadView("Notifications.fxml"); }
    @FXML public Object showRealizations() { setActiveButton(btnRealizations); return loadView("Realizations.fxml"); }
    @FXML public Object showRules() { setActiveButton(btnRules); return loadView("Rules.fxml"); }
    @FXML public Object showSettings() { setActiveButton(btnSettings); return loadView("Settings.fxml"); }
    @FXML public Object showWelcome() { 
        setActiveButton(null); 
        return loadView("Welcome.fxml"); 
    }

    public Object loadView(String fxmlFile) {
        try {
            // Show sidebar for all views except Welcome
            if (fxmlFile.equals("Welcome.fxml")) {
                setSidebarVisible(false);
            } else {
                setSidebarVisible(true);
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/monitoring/fxml/" + fxmlFile));
            Node view = loader.load();
            contentArea.getChildren().setAll(view);
            return loader.getController();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void setSidebarVisible(boolean visible) {
        if (sidebar != null) {
            sidebar.setVisible(visible);
            sidebar.setManaged(visible);
        }
    }
}
