package com.monitoring.controller;

import com.monitoring.model.Task;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AddTaskDialogController {

    @FXML private TextField titleField;
    @FXML private TextArea descArea;
    @FXML private ComboBox<Integer> importanceCombo;
    @FXML private ComboBox<Integer> urgencyCombo;
    @FXML private TextField estTimeField;
    @FXML private DatePicker dueDatePicker;

    private Task task;
    private boolean confirmed = false;

    @FXML
    public void initialize() {
        importanceCombo.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        importanceCombo.setValue(3);
        urgencyCombo.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        urgencyCombo.setValue(3);
    }

    @FXML
    public void handleAddTask() {
        if (titleField.getText().isEmpty()) {
            titleField.setStyle("-fx-border-color: red;");
            return;
        }

        task = new Task();
        task.setTitle(titleField.getText());
        task.setDescription(descArea.getText());
        task.setImportance(importanceCombo.getValue());
        task.setUrgency(urgencyCombo.getValue());
        
        try {
            task.setDurationEst(Integer.parseInt(estTimeField.getText()));
        } catch (NumberFormatException e) {
            task.setDurationEst(0);
        }

        if (dueDatePicker.getValue() != null) {
            task.setDueDate(dueDatePicker.getValue().toString());
        }

        confirmed = true;
        ((Stage) titleField.getScene().getWindow()).close();
    }

    public Task getTask() {
        return task;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
