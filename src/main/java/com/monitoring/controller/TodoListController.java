package com.monitoring.controller;

import com.monitoring.dao.ObjectiveDAO;
import com.monitoring.dao.TaskDAO;
import com.monitoring.model.Task;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign2.MaterialDesignD;
import org.kordamp.ikonli.materialdesign2.MaterialDesignP;

import java.util.HashMap;
import java.util.Map;

public class TodoListController {

    @FXML private TableView<Task> taskTable;
    @FXML private TableColumn<Task, String> titleCol;
    @FXML private TableColumn<Task, String> statusCol;
    @FXML private TableColumn<Task, Integer> importanceCol;
    @FXML private TableColumn<Task, Integer> urgencyCol;
    @FXML private TableColumn<Task, Integer> estTimeCol;
    @FXML private TableColumn<Task, Void> doneCol;
    @FXML private TableColumn<Task, Void> timerCol;
    @FXML private TableColumn<Task, Void> deleteCol;

    @FXML private TextField titleField;
    @FXML private TextArea descArea;
    @FXML private ComboBox<Integer> importanceCombo;
    @FXML private ComboBox<Integer> urgencyCombo;
    @FXML private TextField estTimeField;
    @FXML private DatePicker dueDatePicker;

    @FXML private TableView<Task> subTaskTable;
    @FXML private TableColumn<Task, String> subTitleCol;
    @FXML private TableColumn<Task, String> subStatusCol;
    @FXML private TableColumn<Task, Integer> subImportanceCol;
    @FXML private TableColumn<Task, Integer> subUrgencyCol;
    @FXML private TableColumn<Task, Integer> subEstTimeCol;
    @FXML private TableColumn<Task, Void> subDoneCol;
    @FXML private TableColumn<Task, Void> subTimerCol;
    @FXML private TableColumn<Task, Void> subDeleteCol;
    
    @FXML private TextField subTaskTitleField;

    private TaskDAO taskDAO = new TaskDAO();
    private ObjectiveDAO objectiveDAO = new ObjectiveDAO();
    private ObservableList<Task> taskList = FXCollections.observableArrayList();
    private ObservableList<Task> subTaskList = FXCollections.observableArrayList();

    private final Map<Integer, Long> taskElapsedMillis = new HashMap<>();
    private final Map<Integer, Timeline> taskTimelines = new HashMap<>();

    @FXML
    public void initialize() {
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        importanceCol.setCellValueFactory(new PropertyValueFactory<>("importance"));
        urgencyCol.setCellValueFactory(new PropertyValueFactory<>("urgency"));
        estTimeCol.setCellValueFactory(new PropertyValueFactory<>("durationEst"));

        subTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        subStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        subImportanceCol.setCellValueFactory(new PropertyValueFactory<>("importance"));
        subUrgencyCol.setCellValueFactory(new PropertyValueFactory<>("urgency"));
        subEstTimeCol.setCellValueFactory(new PropertyValueFactory<>("durationEst"));

        setupActionColumns();
        setupSubTaskActionColumns();

        importanceCombo.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        importanceCombo.setValue(3);
        urgencyCombo.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        urgencyCombo.setValue(3);

        subTaskTable.setItems(subTaskList);
        loadTasks();

        taskTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadSubTasks(newVal.getId());
            } else {
                subTaskList.clear();
            }
        });

        setupRowFactories();
    }

    private void setupRowFactories() {
        javafx.util.Callback<TableView<Task>, TableRow<Task>> rowFactory = tv -> new TableRow<Task>() {
            @Override
            protected void updateItem(Task item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("task-row-urgent-important", "task-row-important", "task-row-urgent", "task-row-normal", "task-row-selected");
                
                if (item != null && !empty) {
                    if (isSelected()) {
                        getStyleClass().add("task-row-selected");
                    } else {
                        if (item.getImportance() >= 3 && item.getUrgency() >= 3) {
                            getStyleClass().add("task-row-urgent-important");
                        } else if (item.getImportance() >= 3) {
                            getStyleClass().add("task-row-important");
                        } else if (item.getUrgency() >= 3) {
                            getStyleClass().add("task-row-urgent");
                        } else {
                            getStyleClass().add("task-row-normal");
                        }
                    }
                }
            }

            {
                selectedProperty().addListener((obs, oldVal, newVal) -> {
                    if (getItem() != null) {
                        getStyleClass().removeAll("task-row-urgent-important", "task-row-important", "task-row-urgent", "task-row-normal", "task-row-selected");
                        if (newVal) {
                            getStyleClass().add("task-row-selected");
                        } else {
                            Task item = getItem();
                            if (item.getImportance() >= 3 && item.getUrgency() >= 3) getStyleClass().add("task-row-urgent-important");
                            else if (item.getImportance() >= 3) getStyleClass().add("task-row-important");
                            else if (item.getUrgency() >= 3) getStyleClass().add("task-row-urgent");
                            else getStyleClass().add("task-row-normal");
                        }
                    }
                });
            }
        };

        taskTable.setRowFactory(rowFactory);
        subTaskTable.setRowFactory(rowFactory);
    }

    @FXML
    public void sortByEisenhower() {
        if (taskList.isEmpty()) return;
        
        FXCollections.sort(taskList, (a, b) -> {
            int scoreA = a.getEisenhowerScore();
            int scoreB = b.getEisenhowerScore();
            int scoreCompare = Integer.compare(scoreB, scoreA);
            if (scoreCompare != 0) return scoreCompare;
            
            // Secondary sorts
            int impCompare = Integer.compare(b.getImportance(), a.getImportance());
            if (impCompare != 0) return impCompare;
            
            return Integer.compare(b.getUrgency(), a.getUrgency());
        });
        
        taskTable.refresh();
        com.monitoring.services.NotificationService.showNotification("Tri terminé", "Priorité Eisenhower appliquée");
    }

    private void loadTasks() {
        taskList.setAll(taskDAO.getBacklogTasks());
        for (Task t : taskList) {
            if (!taskElapsedMillis.containsKey(t.getId())) {
                taskElapsedMillis.put(t.getId(), (long) t.getDurationReal() * 1000);
            }
        }
        taskTable.setItems(taskList);
    }

    @FXML
    public void addTask() {
        if (titleField.getText().isEmpty()) return;

        Task task = new Task();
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

        taskDAO.insertTask(task);
        loadTasks();
        clearFields();
    }

    @FXML
    public void deleteTask() {
        Task selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            stopTimerForTask(selected.getId());
            taskElapsedMillis.remove(selected.getId());
            taskDAO.deleteTask(selected.getId());
            loadTasks();
        }
    }

    private void loadSubTasks(int parentId) {
        subTaskList.setAll(taskDAO.getSubTasks(parentId));
        subTaskTable.setItems(subTaskList);
        updateTimersForList(subTaskList);
    }

    private void updateTimersForList(ObservableList<Task> tasks) {
        for (Task t : tasks) {
            if (!taskElapsedMillis.containsKey(t.getId())) {
                taskElapsedMillis.put(t.getId(), (long) t.getDurationReal() * 1000);
            }
        }
    }

    @FXML
    public void addSubTask() {
        Task parent = taskTable.getSelectionModel().getSelectedItem();
        if (parent == null) return;
        if (subTaskTitleField.getText().isEmpty()) return;

        Task sub = new Task();
        sub.setTitle(subTaskTitleField.getText());
        sub.setParentId(parent.getId());
        sub.setImportance(parent.getImportance());
        sub.setUrgency(parent.getUrgency());

        taskDAO.insertTask(sub);
        loadSubTasks(parent.getId());
        subTaskTitleField.clear();
    }

    private String formatElapsed(long millis) {
        long totalSecs = millis / 1000;
        long hours = totalSecs / 3600;
        long mins = (totalSecs % 3600) / 60;
        long secs = totalSecs % 60;
        if (hours > 0) return String.format("%d:%02d:%02d", hours, mins, secs);
        return String.format("%02d:%02d", mins, secs);
    }

    private boolean isTimerRunning(int taskId) {
        Timeline tl = taskTimelines.get(taskId);
        return tl != null && tl.getStatus() == Animation.Status.RUNNING;
    }

    private void stopTimerForTask(int taskId) {
        Timeline tl = taskTimelines.get(taskId);
        if (tl != null) {
            tl.stop();
            taskTimelines.remove(taskId);
        }
    }

    private void setupSubTaskActionColumns() {
        subDoneCol.setCellFactory(param -> new TableCell<>() {
            private final CheckBox cb = new CheckBox();
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Task sub = getTableView().getItems().get(getIndex());
                    cb.setSelected("DONE".equals(sub.getStatus()));
                    cb.setOnAction(e -> {
                        sub.setStatus(cb.isSelected() ? "DONE" : "TODO");
                        taskDAO.updateTask(sub);
                        if (sub.getObjectiveId() != null) objectiveDAO.recalculateObjectiveStats(sub.getObjectiveId());
                        if (cb.isSelected()) stopTimerForTask(sub.getId());
                        
                        // Check if all subtasks are DONE to mark parent as DONE
                        checkAndAutoMarkParentDone(sub.getParentId());
                        
                        loadSubTasks(sub.getParentId());
                    });
                    setGraphic(cb);
                }
            }
        });

        subTimerCol.setCellFactory(param -> new TableCell<>() {
            private final Button playPauseBtn = new Button();
            private final Label timeLabel = new Label("00:00");
            private final Button deleteBtn = new Button();
            private final HBox container = new HBox(8);

            {
                playPauseBtn.getStyleClass().add("btn-icon");
                playPauseBtn.setStyle("-fx-padding: 2 4;");
                
                deleteBtn.getStyleClass().add("btn-icon");
                FontIcon delIcon = new FontIcon(MaterialDesignD.DELETE_OUTLINE);
                delIcon.setIconSize(18);
                delIcon.setIconColor(Color.web("#F44336"));
                deleteBtn.setGraphic(delIcon);

                timeLabel.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 13px; -fx-text-fill: #455A64;");
                timeLabel.setMinWidth(60);
                timeLabel.setAlignment(Pos.CENTER);
                
                container.setAlignment(Pos.CENTER_RIGHT);
                container.setPadding(new javafx.geometry.Insets(0, 5, 0, 0));
                container.setSpacing(5);
                container.getChildren().addAll(playPauseBtn, timeLabel, deleteBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Task sub = getTableView().getItems().get(getIndex());
                    int taskId = sub.getId();
                    long elapsed = taskElapsedMillis.getOrDefault(taskId, (long) sub.getDurationReal() * 1000);
                    timeLabel.setText(formatElapsed(elapsed));
                    
                    boolean isDone = "DONE".equals(sub.getStatus());
                    boolean running = isTimerRunning(taskId);
                    updateIcon(running);

                    playPauseBtn.setDisable(isDone);
                    timeLabel.setOpacity(isDone ? 0.4 : 1.0);
                    if (isDone) stopTimerForTask(taskId);

                    playPauseBtn.setOnAction(e -> {
                        if (isTimerRunning(taskId)) {
                            pauseTaskTimer(sub, timeLabel);
                            updateIcon(false);
                        } else {
                            startTaskTimer(sub, timeLabel);
                            updateIcon(true);
                        }
                    });

                    deleteBtn.setOnAction(e -> {
                        stopTimerForTask(taskId);
                        taskElapsedMillis.remove(taskId);
                        int pId = sub.getParentId();
                        taskDAO.deleteTask(taskId);
                        loadSubTasks(pId);
                    });

                    setGraphic(container);
                }
            }

            private void updateIcon(boolean running) {
                FontIcon icon = new FontIcon(running ? MaterialDesignP.PAUSE : MaterialDesignP.PLAY);
                icon.setIconSize(18);
                icon.setIconColor(Color.web(running ? "#FF9800" : "#4CAF50"));
                playPauseBtn.setGraphic(icon);
            }
        });

        subDeleteCol.setVisible(false);
    }

    private void checkAndAutoMarkParentDone(Integer parentId) {
        if (parentId == null) return;
        
        java.util.List<Task> subTasks = taskDAO.getSubTasks(parentId);
        boolean allDone = !subTasks.isEmpty() && subTasks.stream().allMatch(t -> "DONE".equals(t.getStatus()));
        
        Task parent = taskDAO.getTaskById(parentId);
        if (parent == null) return;

        if (allDone) {
            if (!"DONE".equals(parent.getStatus())) {
                parent.setStatus("DONE");
                taskDAO.updateTask(parent);
                stopTimerForTask(parent.getId());
                loadTasks();
            }
        } else {
            // At least one subtask is not DONE, so parent should be TODO (or IN_PROGRESS if we prefer)
            if ("DONE".equals(parent.getStatus())) {
                parent.setStatus("TODO");
                taskDAO.updateTask(parent);
                loadTasks();
            }
        }
    }

    private void setupActionColumns() {
        doneCol.setCellFactory(param -> new TableCell<>() {
            private final CheckBox cb = new CheckBox();
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Task task = getTableView().getItems().get(getIndex());
                    cb.setSelected("DONE".equals(task.getStatus()));
                    cb.setOnAction(e -> {
                        String newStatus = cb.isSelected() ? "DONE" : "TODO";
                        task.setStatus(newStatus);
                        taskDAO.updateTask(task);
                        
                        // Sync subtasks
                        java.util.List<Task> subs = taskDAO.getSubTasks(task.getId());
                        for (Task s : subs) {
                            s.setStatus(newStatus);
                            taskDAO.updateTask(s);
                            if (cb.isSelected()) stopTimerForTask(s.getId());
                        }

                        if (task.getObjectiveId() != null) objectiveDAO.recalculateObjectiveStats(task.getObjectiveId());
                        if (cb.isSelected()) stopTimerForTask(task.getId());
                        loadTasks();
                        if (taskTable.getSelectionModel().getSelectedItem() != null && 
                            taskTable.getSelectionModel().getSelectedItem().getId() == task.getId()) {
                            loadSubTasks(task.getId());
                        }
                    });
                    setGraphic(cb);
                }
            }
        });

        timerCol.setCellFactory(param -> new TableCell<>() {
            private final Button playPauseBtn = new Button();
            private final Label timeLabel = new Label("00:00");
            private final Button deleteBtn = new Button();
            private final HBox container = new HBox(8);

            {
                playPauseBtn.getStyleClass().add("btn-icon");
                playPauseBtn.setStyle("-fx-padding: 2 4;");
                
                deleteBtn.getStyleClass().add("btn-icon");
                FontIcon delIcon = new FontIcon(MaterialDesignD.DELETE_OUTLINE);
                delIcon.setIconSize(18);
                delIcon.setIconColor(Color.web("#F44336"));
                deleteBtn.setGraphic(delIcon);

                timeLabel.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 13px; -fx-text-fill: #455A64;");
                timeLabel.setMinWidth(60);
                timeLabel.setAlignment(Pos.CENTER);
                
                container.setAlignment(Pos.CENTER_RIGHT);
                container.setPadding(new javafx.geometry.Insets(0, 5, 0, 0));
                container.setSpacing(5);
                container.getChildren().addAll(playPauseBtn, timeLabel, deleteBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Task task = getTableView().getItems().get(getIndex());
                    int taskId = task.getId();
                    long elapsed = taskElapsedMillis.getOrDefault(taskId, (long) task.getDurationReal() * 1000);
                    timeLabel.setText(formatElapsed(elapsed));
                    
                    boolean isDone = "DONE".equals(task.getStatus());
                    boolean running = isTimerRunning(taskId);
                    updateIcon(running);

                    playPauseBtn.setDisable(isDone);
                    timeLabel.setOpacity(isDone ? 0.4 : 1.0);
                    if (isDone) stopTimerForTask(taskId);

                    playPauseBtn.setOnAction(e -> {
                        if (isTimerRunning(taskId)) {
                            pauseTaskTimer(task, timeLabel);
                            updateIcon(false);
                        } else {
                            startTaskTimer(task, timeLabel);
                            updateIcon(true);
                        }
                    });

                    deleteBtn.setOnAction(e -> {
                        stopTimerForTask(taskId);
                        taskElapsedMillis.remove(taskId);
                        taskDAO.deleteTask(taskId);
                        loadTasks();
                    });

                    setGraphic(container);
                }
            }

            private void updateIcon(boolean running) {
                FontIcon icon = new FontIcon(running ? MaterialDesignP.PAUSE : MaterialDesignP.PLAY);
                icon.setIconSize(18);
                icon.setIconColor(Color.web(running ? "#FF9800" : "#4CAF50"));
                playPauseBtn.setGraphic(icon);
            }
        });

        deleteCol.setVisible(false);
    }

    private void startTaskTimer(Task task, Label timeLabel) {
        int taskId = task.getId();
        if (!taskElapsedMillis.containsKey(taskId)) {
            taskElapsedMillis.put(taskId, (long) task.getDurationReal() * 1000);
        }
        if (taskTimelines.containsKey(taskId)) {
            taskTimelines.get(taskId).play();
            return;
        }
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            long elapsed = taskElapsedMillis.getOrDefault(taskId, 0L) + 1000;
            taskElapsedMillis.put(taskId, elapsed);
            timeLabel.setText(formatElapsed(elapsed));
            task.setDurationReal((int) (elapsed / 1000));
            if ((elapsed / 1000) % 10 == 0) taskDAO.updateTask(task);
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        taskTimelines.put(taskId, timeline);
        timeline.play();
        task.setStatus("IN_PROGRESS");
        taskDAO.updateTask(task);
    }

    public void selectTaskById(int taskId) {
        for (Task t : taskList) {
            if (t.getId() == taskId) {
                taskTable.getSelectionModel().select(t);
                taskTable.scrollTo(t);
                return;
            }
        }
    }

    private void pauseTaskTimer(Task task, Label timeLabel) {
        int taskId = task.getId();
        Timeline tl = taskTimelines.get(taskId);
        if (tl != null) tl.pause();
        long elapsed = taskElapsedMillis.getOrDefault(taskId, 0L);
        task.setDurationReal((int) (elapsed / 1000));
        taskDAO.updateTask(task);
    }

    private void clearFields() {
        titleField.clear();
        descArea.clear();
        importanceCombo.setValue(3);
        urgencyCombo.setValue(3);
        estTimeField.clear();
        dueDatePicker.setValue(null);
    }
}
