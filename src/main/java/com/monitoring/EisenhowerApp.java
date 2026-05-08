package com.monitoring;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class EisenhowerApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        try {
            primaryStage = stage;

            // Initialize DB
            com.monitoring.utils.DBConnection.getConnection();
            
            loadMainScreen();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Erreur de démarrage", "L'application n'a pas pu démarrer.", e.getMessage());
        }
    }

    public static void loadLoginScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(EisenhowerApp.class.getResource("/com/monitoring/fxml/Login.fxml"));
            Scene scene = new Scene(loader.load(), 450, 350);
            scene.getStylesheets()
                    .add(EisenhowerApp.class.getResource("/com/monitoring/css/style.css").toExternalForm());
            primaryStage.setTitle("NT-MANAGE - Connexion");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadMainScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(EisenhowerApp.class.getResource("/com/monitoring/fxml/Main.fxml"));
            Scene scene = new Scene(loader.load(), 1280, 800);

            // Always load the main Material Design stylesheet
            scene.getStylesheets()
                    .add(EisenhowerApp.class.getResource("/com/monitoring/css/style.css").toExternalForm());

            primaryStage.setTitle("NT-MANAGE - Gestionnaire de Temps");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void showErrorAlert(String title, String header, String content) {
        javafx.application.Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
