package com.monitoring.controller;

import com.monitoring.model.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class TaskSelectorDialogController {

    @FXML private ListView<Task> taskListView;

    private List<Task> confirmedTasks = new ArrayList<>();
    private boolean confirmed = false;

    @FXML
    public void initialize() {
        // On désactive la sélection multiple standard pour éviter les conflits 
        // car on gère nous-mêmes le système de list de contrôle (checklist).
        taskListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        
        taskListView.setCellFactory(param -> new ListCell<>() {
            private final CheckBox checkBox = new CheckBox();
            private final Label label = new Label();
            private final HBox container = new HBox(12, checkBox, label);

            {
                container.setAlignment(Pos.CENTER_LEFT);
                container.setPadding(new Insets(5, 10, 5, 10));
                
                // La checkbox ne doit pas intercepter les clics, on gère tout au niveau de la cellule
                checkBox.setMouseTransparent(true);
                checkBox.setFocusTraversable(false);

                // Clic sur toute la ligne pour basculer l'état
                setOnMouseClicked(e -> {
                    Task task = getItem();
                    if (task != null) {
                        if (confirmedTasks.contains(task)) {
                            confirmedTasks.remove(task);
                        } else {
                            confirmedTasks.add(task);
                        }
                        // Forcer la mise à jour visuelle immédiate
                        checkBox.setSelected(confirmedTasks.contains(task));
                        updateRowStyle();
                    }
                });
            }

            private void updateRowStyle() {
                if (confirmedTasks.contains(getItem())) {
                    setStyle("-fx-background-color: #e3f2fd;");
                } else {
                    setStyle("");
                }
            }

            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                if (empty || task == null) {
                    setGraphic(null);
                    setText(null);
                    setStyle("");
                } else {
                    label.setText(task.getTitle() + " [" + task.getImportanceText() + "] (" + task.getStatus() + ")");
                    checkBox.setSelected(confirmedTasks.contains(task));
                    updateRowStyle();
                    setGraphic(container);
                }
            }
        });
    }

    public void setAvailableTasks(List<Task> tasks) {
        taskListView.getItems().setAll(tasks);
    }

    @FXML
    public void handleConfirm() {
        if (confirmedTasks.isEmpty()) {
            return;
        }
        confirmed = true;
        close();
    }

    @FXML
    public void handleCancel() {
        confirmed = false;
        close();
    }

    private void close() {
        ((Stage) taskListView.getScene().getWindow()).close();
    }

    public List<Task> getConfirmedTasks() {
        return confirmedTasks;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}

