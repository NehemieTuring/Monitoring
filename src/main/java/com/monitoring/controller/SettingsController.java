package com.monitoring.controller;

import com.monitoring.dao.TaskDAO;
import com.monitoring.services.ExportService;
import com.monitoring.services.NotificationService;
import com.monitoring.utils.DBConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.Optional;

public class SettingsController {

    private TaskDAO taskDAO = new TaskDAO();

    @FXML
    public void initialize() {
        // Core features initialization
    }

    @FXML
    public void saveSettings() {
        NotificationService.showNotification("Succès", "Action effectuée.");
    }

    @FXML
    public void restartApplication() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de réinitialisation");
        alert.setHeaderText("Voulez-vous vraiment TOUT supprimer ?");
        alert.setContentText("Cette action est irréversible. L'application redeviendra comme neuve.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            DBConnection.resetDatabase();
            NotificationService.showNotification("Réinitialisation réussie", "L'application a été remise à zéro.");
            
            // Redirect to dashboard to show empty state
            MainController.getInstance().showDashboard();
        }
    }

    @FXML
    public void exportPdf() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter Rapport PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            ExportService.exportTasksToPDF(taskDAO.getAllTasks(), file.getAbsolutePath());
            NotificationService.showNotification("Export PDF Réussi", "Fichier sauvegardé : " + file.getName());
        }
    }
}
