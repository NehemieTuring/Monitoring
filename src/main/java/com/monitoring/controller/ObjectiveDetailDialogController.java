package com.monitoring.controller;

import com.monitoring.dao.ObjectiveDAO;
import com.monitoring.dao.TaskDAO;
import com.monitoring.model.Objective;
import com.monitoring.model.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign2.MaterialDesignM;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class ObjectiveDetailDialogController {

    @FXML private Label titleLabel;
    @FXML private Label dateLabel;
    @FXML private ProgressBar progressBar;
    @FXML private Label progressPercentLabel;
    @FXML private Label taskCountLabel;
    @FXML private VBox tasksContainer;

    private Objective objective;
    private ObjectiveDAO objectiveDAO = new ObjectiveDAO();
    private TaskDAO taskDAO = new TaskDAO();
    private List<Task> tasks;

    public void setObjective(Objective objective) {
        this.objective = objective;
        this.titleLabel.setText(objective.getTitle());
        this.dateLabel.setText("D'ici le : " + objective.getEndDate());
        loadTasks();
    }

    private void loadTasks() {
        tasks = taskDAO.getTasksByObjective(objective.getId());
        refreshUI();
    }

    private void refreshUI() {
        tasksContainer.getChildren().clear();

        for (Task task : tasks) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(8, 12, 8, 12));
            row.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-border-color: #e0e0e0; -fx-border-radius: 8;");

            CheckBox cb = new CheckBox(task.getTitle());
            cb.setSelected("DONE".equals(task.getStatus()));
            cb.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(cb, Priority.ALWAYS);
            cb.setStyle("-fx-font-size: 14px; -fx-text-fill: #37474f;");

            cb.setOnAction(e -> {
                task.setStatus(cb.isSelected() ? "DONE" : "TODO");
                taskDAO.updateTask(task);
                objectiveDAO.recalculateObjectiveStats(objective.getId());
                updateUILabels();
            });

            Button removeBtn = new Button();
            FontIcon removeIcon = new FontIcon(MaterialDesignM.MINUS_CIRCLE);
            removeIcon.setIconSize(18);
            removeIcon.setIconColor(Color.web("#F44336"));
            removeBtn.setGraphic(removeIcon);
            removeBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 0;");
            removeBtn.setTooltip(new Tooltip("Retirer de l'objectif"));
            
            removeBtn.setOnAction(e -> handleRemoveTask(task));

            row.getChildren().addAll(cb, removeBtn);
            tasksContainer.getChildren().add(row);
        }
        updateUILabels();
    }

    private void updateUILabels() {
        // Fetch fresh objective data
        List<Objective> all = objectiveDAO.getAllObjectives();
        for(Objective o : all) {
            if(o.getId() == objective.getId()) {
                objective.setCompletedTasksCount(o.getCompletedTasksCount());
                objective.setTargetTasksCount(o.getTargetTasksCount());
                break;
            }
        }

        double progress = objective.getProgress();
        progressBar.setProgress(progress);
        progressPercentLabel.setText(String.format("%.0f%%", progress * 100));
        taskCountLabel.setText(objective.getCompletedTasksCount() + " / " + objective.getTargetTasksCount() + " tâches complétées");
    }

    @FXML
    public void handleAddTask() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/monitoring/fxml/TaskSelectorDialog.fxml"));
            VBox root = loader.load();
            TaskSelectorDialogController controller = loader.getController();

            // Filter tasks that are NOT already in this objective and don't belong to any other objective (or allow moving?)
            // Usually, only tasks without an objective should be shown.
            List<Task> available = taskDAO.getAllTasks().stream()
                    .filter(t -> t.getObjectiveId() == null)
                    .collect(Collectors.toList());

            controller.setAvailableTasks(available);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Sélectionner des tâches");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (controller.isConfirmed()) {
                for (Task task : controller.getConfirmedTasks()) {
                    task.setObjectiveId(objective.getId());
                    taskDAO.updateTask(task);
                }
                objectiveDAO.recalculateObjectiveStats(objective.getId());
                loadTasks();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleRemoveTask(Task task) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Retirer la tâche");
        alert.setHeaderText("Retirer '" + task.getTitle() + "' de cet objectif ?");
        alert.setContentText("La tâche ne sera pas supprimée, elle redeviendra indépendante.");
        
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            task.setObjectiveId(null);
            taskDAO.updateTask(task);
            objectiveDAO.recalculateObjectiveStats(objective.getId());
            loadTasks();
        }
    }

    @FXML
    public void handleClose() {
        ((Stage) titleLabel.getScene().getWindow()).close();
    }
}
