package com.monitoring.controller;

import javafx.fxml.FXML;

public class WelcomeController {

    @FXML
    public void handleCommencer() {
        com.monitoring.dao.SettingDAO settingDAO = new com.monitoring.dao.SettingDAO();
        String reqPwd = settingDAO.getSetting("REQUIRE_PASSWORD_AT_START");
        String storedHash = settingDAO.getSetting("APP_PASSWORD");

        // STRICT CHECK: only show if required AND hash is a valid SHA-256 length (64 chars)
        if ("true".equalsIgnoreCase(reqPwd) && (storedHash != null && storedHash.length() == 64)) {
            showPasswordModal(storedHash);
        } else {
            // No valid password defined or not required
            if (MainController.getInstance() != null) {
                MainController.getInstance().showDashboard();
            }
        }
    }

    private void showPasswordModal(String storedHash) {
        javafx.scene.control.Dialog<String> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Sécurité NT-MANAGE");
        dialog.setHeaderText("Entrez votre mot de passe pour continuer");
        
        javafx.scene.control.ButtonType loginButtonType = new javafx.scene.control.ButtonType("VALIDER", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        javafx.scene.control.ButtonType forgotButtonType = new javafx.scene.control.ButtonType("OUBLIÉ ?", javafx.scene.control.ButtonBar.ButtonData.OTHER);
        dialog.getDialogPane().getButtonTypes().addAll(loginButtonType, javafx.scene.control.ButtonType.CANCEL, forgotButtonType);

        javafx.scene.control.PasswordField passwordField = new javafx.scene.control.PasswordField();
        passwordField.setPromptText("Mot de passe");
        
        javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(10, new javafx.scene.control.Label("Mot de passe :"), passwordField);
        content.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));
        dialog.getDialogPane().setContent(content);

        // Styling the dialog
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/com/monitoring/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("card");

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) return "LOGIN:" + passwordField.getText();
            if (dialogButton == forgotButtonType) return "FORGOT";
            return null;
        });

        java.util.Optional<String> result = dialog.showAndWait();
        result.ifPresent(val -> {
            if ("FORGOT".equals(val)) {
                resetSecurityAndEnter();
            } else if (val.startsWith("LOGIN:")) {
                String pwd = val.substring(6);
                String inputHash = com.monitoring.utils.SecurityUtils.hashPassword(pwd);
                if (inputHash.equals(storedHash)) {
                    if (MainController.getInstance() != null) {
                        MainController.getInstance().showDashboard();
                    }
                } else {
                    com.monitoring.services.NotificationService.showNotification("Erreur", "Mot de passe incorrect.");
                }
            }
        });
    }

    private void resetSecurityAndEnter() {
        com.monitoring.dao.SettingDAO dao = new com.monitoring.dao.SettingDAO();
        dao.saveSetting("REQUIRE_PASSWORD_AT_START", "false");
        dao.saveSetting("APP_PASSWORD", "");
        
        com.monitoring.services.NotificationService.showNotification("Sécurité réinitialisée", "La protection a été désactivée.");
        
        if (MainController.getInstance() != null) {
            MainController.getInstance().showDashboard();
        }
    }
}
