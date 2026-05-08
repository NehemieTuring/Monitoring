package com.monitoring.controller;

import com.monitoring.EisenhowerApp;
import com.monitoring.dao.SettingDAO;
import com.monitoring.utils.SecurityUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

public class LoginController {

    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private SettingDAO settingDAO = new SettingDAO();

    @FXML
    public void handleLogin() {
        String input = passwordField.getText() != null ? passwordField.getText().trim() : "";
        String inputHash = SecurityUtils.hashPassword(input);
        String storedHash = settingDAO.getSetting("APP_PASSWORD");

        if (storedHash != null && !storedHash.isEmpty() && inputHash.equals(storedHash)) {
            MainController.isLoggedIn = true;
            EisenhowerApp.loadMainScreen();
        } else if ((storedHash == null || storedHash.isEmpty()) && input.isEmpty()) {
            // No password set, allow entry if input is empty
            MainController.isLoggedIn = true;
            EisenhowerApp.loadMainScreen();
        } else {
            errorLabel.setText("Mot de passe incorrect.");
        }
    }
}
