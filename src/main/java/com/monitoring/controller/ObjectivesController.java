package com.monitoring.controller;

import com.monitoring.dao.ObjectiveDAO;
import com.monitoring.dao.TaskDAO;
import com.monitoring.model.Objective;
import com.monitoring.model.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.ProgressBarTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign2.MaterialDesignM;
import org.kordamp.ikonli.materialdesign2.MaterialDesignP;
import org.kordamp.ikonli.materialdesign2.MaterialDesignE;
import javafx.stage.Stage;

import java.util.List;
import java.util.stream.Collectors;

public class ObjectivesController {

    @FXML private TableView<Objective> objectiveTable;
    @FXML private TableColumn<Objective, String> titleCol;
    @FXML private TableColumn<Objective, Integer> targetCol;
    @FXML private TableColumn<Objective, Integer> completedCol;
    @FXML private TableColumn<Objective, Double> progressCol;
    @FXML private TableColumn<Objective, Void> actionCol;

    @FXML private TextField titleField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    
    @FXML private ListView<Task> selectedTasksListView;

    private ObjectiveDAO objectiveDAO = new ObjectiveDAO();
    private TaskDAO taskDAO = new TaskDAO();
    private ObservableList<Objective> objectiveList = FXCollections.observableArrayList();
    private ObservableList<Task> selectedTasks = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        targetCol.setCellValueFactory(new PropertyValueFactory<>("targetTasksCount"));
        completedCol.setCellValueFactory(new PropertyValueFactory<>("completedTasksCount"));
        
        progressCol.setCellValueFactory(cellData -> {
            Objective obj = cellData.getValue();
            return new javafx.beans.property.SimpleDoubleProperty(obj.getProgress()).asObject();
        });
        progressCol.setCellFactory(ProgressBarTableCell.forTableColumn());

        setupActionColumn();
        loadObjectives();
        selectedTasksListView.setItems(selectedTasks);
    }

    private void setupActionColumn() {
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button plusBtn = new Button();
            private final Button minusBtn = new Button();
            private final Button viewBtn = new Button();
            private final HBox container = new HBox(6);

            {
                FontIcon eyeIcon = new FontIcon(MaterialDesignE.EYE);
                eyeIcon.setIconSize(18);
                eyeIcon.setIconColor(Color.web("#2196F3"));
                viewBtn.setGraphic(eyeIcon);
                viewBtn.getStyleClass().add("btn-icon");
                viewBtn.setTooltip(new Tooltip("Voir les détails"));

                FontIcon plusIcon = new FontIcon(MaterialDesignP.PLUS_CIRCLE);
                plusIcon.setIconSize(18);
                plusIcon.setIconColor(Color.web("#4CAF50"));
                plusBtn.setGraphic(plusIcon);
                plusBtn.getStyleClass().add("btn-icon");
                plusBtn.setTooltip(new Tooltip("+1 tâche complétée"));

                FontIcon minusIcon = new FontIcon(MaterialDesignM.MINUS_CIRCLE);
                minusIcon.setIconSize(18);
                minusIcon.setIconColor(Color.web("#F44336"));
                minusBtn.setGraphic(minusIcon);
                minusBtn.getStyleClass().add("btn-icon");
                minusBtn.setTooltip(new Tooltip("-1 tâche complétée"));

                container.setAlignment(Pos.CENTER);
                container.getChildren().addAll(viewBtn, plusBtn, minusBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Objective obj = getTableView().getItems().get(getIndex());
                    viewBtn.setOnAction(e -> showDetails(obj));
                    plusBtn.setOnAction(e -> {
                        int current = obj.getCompletedTasksCount();
                        if (current < obj.getTargetTasksCount()) {
                            obj.setCompletedTasksCount(current + 1);
                            objectiveDAO.updateObjective(obj);
                            loadObjectives();
                        }
                    });
                    minusBtn.setOnAction(e -> {
                        int current = obj.getCompletedTasksCount();
                        if (current > 0) {
                            obj.setCompletedTasksCount(current - 1);
                            objectiveDAO.updateObjective(obj);
                            loadObjectives();
                        }
                    });
                    setGraphic(container);
                }
            }
        });
    }

    private void loadObjectives() {
        objectiveList.setAll(objectiveDAO.getAllObjectives());
        objectiveTable.setItems(objectiveList);
    }

    private void showDetails(Objective obj) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/monitoring/fxml/ObjectiveDetailDialog.fxml"));
            javafx.scene.Parent root = loader.load();
            ObjectiveDetailDialogController controller = loader.getController();
            controller.setObjective(obj);

            Stage stage = new Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Détails de l'objectif");
            stage.setScene(new javafx.scene.Scene(root));
            stage.initOwner((Stage) objectiveTable.getScene().getWindow());
            stage.showAndWait();
            
            loadObjectives();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void addObjective() {
        if (titleField.getText().isEmpty()) return;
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
        loadObjectives();
        clearFields();
    }

    @FXML
    public void addExistingTask() {
        List<Task> available = taskDAO.getAllTasks();
        List<Task> filtered = available.stream()
                .filter(t -> t.getObjectiveId() == null)
                .filter(t -> selectedTasks.stream().noneMatch(st -> st.getId() == t.getId()))
                .collect(Collectors.toList());
        if (filtered.isEmpty()) {
            com.monitoring.services.NotificationService.showNotification("Info", "Toutes les tâches sont déjà affectées.");
            return;
        }
        ChoiceDialog<Task> dialog = new ChoiceDialog<>(filtered.get(0), filtered);
        dialog.setTitle("Ajouter une tâche existante");
        dialog.setHeaderText("Sélectionnez une tâche à lier à cet objectif");
        dialog.setContentText("Tâche :");
        dialog.showAndWait().ifPresent(selectedTasks::add);
    }

    @FXML
    public void createNewTaskForObjective() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/monitoring/fxml/AddTaskDialog.fxml"));
            javafx.scene.Parent root = loader.load();
            AddTaskDialogController controller = loader.getController();
            Stage stage = new Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Nouvelle Tâche Indépendante");
            stage.setScene(new javafx.scene.Scene(root));
            stage.showAndWait();
            if (controller.isConfirmed()) {
                Task newTask = controller.getTask();
                taskDAO.insertTask(newTask);
                selectedTasks.add(newTask);
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void deleteObjective() {
        Objective selected = objectiveTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            objectiveDAO.deleteObjective(selected.getId());
            loadObjectives();
        }
    }

    public void selectObjectiveById(int objId) {
        for (Objective obj : objectiveList) {
            if (obj.getId() == objId) {
                objectiveTable.getSelectionModel().select(obj);
                objectiveTable.scrollTo(obj);
                return;
            }
        }
    }

    private void clearFields() {
        titleField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        selectedTasks.clear();
    }
}
