package com.monitoring.controller;

import com.monitoring.dao.ObjectiveDAO;
import com.monitoring.dao.TaskDAO;
import com.monitoring.model.Objective;
import com.monitoring.model.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class FixSessionObjectiveDialogController {

    @FXML private TextField titleField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private ListView<Task> sessionTasksListView;

    private ObjectiveDAO objectiveDAO = new ObjectiveDAO();
    private TaskDAO taskDAO = new TaskDAO();
    private ObservableList<Task> sessionTasks = FXCollections.observableArrayList();
    private boolean confirmed = false;
    private final java.util.Set<Task> selectedTasks = new java.util.HashSet<>();

    @FXML
    public void initialize() {
        sessionTasksListView.setItems(sessionTasks);
        sessionTasksListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        
        sessionTasksListView.setPlaceholder(new Label("Aucune tâche disponible dans cette session."));

        sessionTasksListView.setCellFactory(param -> new ListCell<>() {
            private final CheckBox checkBox = new CheckBox();
            private final Label label = new Label();
            private final javafx.scene.layout.HBox container = new javafx.scene.layout.HBox(12, checkBox, label);

            {
                container.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                
                checkBox.setOnAction(e -> {
                    if (getItem() != null) {
                        if (checkBox.isSelected()) selectedTasks.add(getItem());
                        else selectedTasks.remove(getItem());
                    }
                });

                setOnMouseClicked(e -> {
                    if (getItem() != null) {
                        if (selectedTasks.contains(getItem())) {
                            selectedTasks.remove(getItem());
                            checkBox.setSelected(false);
                        } else {
                            selectedTasks.add(getItem());
                            checkBox.setSelected(true);
                        }
                        e.consume();
                    }
                });
            }

            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                if (empty || task == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    label.setText(task.getTitle() + " [" + task.getImportanceText() + "] (" + task.getStatus() + ")");
                    checkBox.setSelected(selectedTasks.contains(task));
                    setGraphic(container);
                }
            }
        });
    }

    public void setSessionTasks(List<Task> tasks) {
        this.sessionTasks.setAll(tasks);
    }

    @FXML
    public void handleConfirm() {
        if (titleField.getText().isEmpty()) {
            com.monitoring.services.NotificationService.showNotification("Erreur", "Le titre est requis.");
            return;
        }

        if (selectedTasks.isEmpty()) {
            com.monitoring.services.NotificationService.showNotification("Info", "Sélectionnez au moins une tâche.");
            return;
        }

        Objective obj = new Objective();
        obj.setTitle(titleField.getText());
        obj.setTargetTasksCount(selectedTasks.size());
        if (startDatePicker.getValue() != null) obj.setStartDate(startDatePicker.getValue().toString());
        if (endDatePicker.getValue() != null) obj.setEndDate(endDatePicker.getValue().toString());

        int objectiveId = objectiveDAO.insertObjective(obj);
        if (objectiveId != -1) {
            for (Task task : selectedTasks) {
                task.setObjectiveId(objectiveId);
                taskDAO.updateTask(task);
            }
        }

        confirmed = true;
        close();
    }

    @FXML
    public void handleCancel() {
        close();
    }

    private void close() {
        ((Stage) titleField.getScene().getWindow()).close();
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
