package com.monitoring.controller;

import com.monitoring.dao.ObjectiveDAO;
import com.monitoring.dao.SessionDAO;
import com.monitoring.dao.TaskDAO;
import com.monitoring.model.Session;
import com.monitoring.model.Task;
import com.monitoring.services.NotificationService;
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
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign2.MaterialDesignD;
import org.kordamp.ikonli.materialdesign2.MaterialDesignP;
import org.kordamp.ikonli.materialdesign2.MaterialDesignT;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.kordamp.ikonli.materialdesign2.MaterialDesignB;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SessionsController {

    @FXML private ScrollPane selectionView;
    @FXML private ScrollPane activeView;
    @FXML private VBox sessionsContainer;
    
    @FXML private Label headerDateLabel;
    @FXML private Label headerTimeLabel;
    @FXML private Label activeHeaderDateLabel;
    @FXML private Label activeHeaderTimeLabel;

    @FXML private TextField sessionNameField;
    @FXML private TextField durationField;

    @FXML private TableView<Task> sessionTasksTable;
    @FXML private TableColumn<Task, String> titleCol;
    @FXML private TableColumn<Task, String> statusCol;
    @FXML private TableColumn<Task, Integer> importanceCol;
    @FXML private TableColumn<Task, Integer> urgencyCol;
    @FXML private TableColumn<Task, Integer> estTimeCol;
    @FXML private TableColumn<Task, Void> doneCol;
    @FXML private TableColumn<Task, Void> timerCol;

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

    private SessionDAO sessionDAO = new SessionDAO();
    private TaskDAO taskDAO = new TaskDAO();
    private ObjectiveDAO objectiveDAO = new ObjectiveDAO();
    
    private ObservableList<Task> currentSessionTasks = FXCollections.observableArrayList();
    private ObservableList<Task> subTasks = FXCollections.observableArrayList();

    private final Map<Integer, Long> taskElapsedMillis = new HashMap<>();
    private final Map<Integer, Timeline> taskTimelines = new HashMap<>();

    private Session currentSession;
    private Timeline clockTimeline;


    @FXML
    public void initialize() {
        setupClock();
        loadSessions();
        setupTableColumns();

        setupRowFactories();

        sessionTasksTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadSubTasks(newVal.getId());
            } else {
                subTasks.clear();
            }
        });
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

        sessionTasksTable.setRowFactory(rowFactory);
        subTaskTable.setRowFactory(rowFactory);
    }

    private void setupTableColumns() {
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        importanceCol.setCellValueFactory(new PropertyValueFactory<>("importance"));
        urgencyCol.setCellValueFactory(new PropertyValueFactory<>("urgency"));
        estTimeCol.setCellValueFactory(new PropertyValueFactory<>("durationEst"));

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
                            if (cb.isSelected()) stopTaskTimerLocal(s.getId());
                        }

                        if (task.getObjectiveId() != null) objectiveDAO.recalculateObjectiveStats(task.getObjectiveId());
                        if (cb.isSelected()) stopTaskTimerLocal(task.getId());
                        loadSessionTasks(currentSession.getId());
                        if (sessionTasksTable.getSelectionModel().getSelectedItem() != null && 
                            sessionTasksTable.getSelectionModel().getSelectedItem().getId() == task.getId()) {
                            loadSubTasks(task.getId());
                        }
                    });
                    setGraphic(cb);
                }
            }
        });

        timerCol.setCellFactory(param -> new TableCell<>() {
            private final Button playPauseBtn = new Button();
            private final Label timeLabelLocal = new Label("00:00");
            private final Button deleteBtn = new Button();
            private final HBox container = new HBox(5);

            {
                playPauseBtn.getStyleClass().add("btn-icon");
                playPauseBtn.setStyle("-fx-padding: 2 4;");
                deleteBtn.getStyleClass().add("btn-icon");
                FontIcon delIcon = new FontIcon(MaterialDesignD.DELETE_OUTLINE);
                delIcon.setIconSize(18);
                delIcon.setIconColor(Color.web("#F44336"));
                deleteBtn.setGraphic(delIcon);
                timeLabelLocal.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 13px;");
                timeLabelLocal.setMinWidth(60);
                timeLabelLocal.setAlignment(Pos.CENTER);
                container.setAlignment(Pos.CENTER_RIGHT);
                container.getChildren().addAll(playPauseBtn, timeLabelLocal, deleteBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Task task = getTableView().getItems().get(getIndex());
                    int taskId = task.getId();
                    long elapsed = taskElapsedMillis.getOrDefault(taskId, (long) task.getDurationReal() * 1000);
                    timeLabelLocal.setText(formatElapsed(elapsed));
                    
                    boolean isDone = "DONE".equals(task.getStatus());
                    boolean running = isTaskTimerRunning(taskId);
                    updateIcon(running);

                    playPauseBtn.setDisable(isDone);
                    timeLabelLocal.setOpacity(isDone ? 0.4 : 1.0);

                    playPauseBtn.setOnAction(e -> {
                        if (isTaskTimerRunning(taskId)) {
                            pauseTaskTimerLocal(task, timeLabelLocal);
                        } else {
                            startTaskTimerLocal(task, timeLabelLocal);
                        }
                        loadSessionTasks(currentSession.getId());
                    });

                    deleteBtn.setOnAction(e -> {
                        stopTaskTimerLocal(taskId);
                        taskDAO.deleteTask(taskId);
                        loadSessionTasks(currentSession.getId());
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

        sessionTasksTable.setItems(currentSessionTasks);

        subTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        subStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        subImportanceCol.setCellValueFactory(new PropertyValueFactory<>("importance"));
        subUrgencyCol.setCellValueFactory(new PropertyValueFactory<>("urgency"));
        subEstTimeCol.setCellValueFactory(new PropertyValueFactory<>("durationEst"));
        
        setupSubTaskTableColumns();
    }

    private void setupSubTaskTableColumns() {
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
                        if (cb.isSelected()) stopTaskTimerLocal(sub.getId());
                        
                        checkAndAutoMarkParentDone(sub.getParentId());
                        loadSubTasks(sub.getParentId());
                    });
                    setGraphic(cb);
                }
            }
        });

        subTimerCol.setCellFactory(param -> new TableCell<>() {
            private final Button playPauseBtn = new Button();
            private final Label timeLabelLocal = new Label("00:00");
            private final Button deleteBtn = new Button();
            private final HBox container = new HBox(5);

            {
                playPauseBtn.getStyleClass().add("btn-icon");
                playPauseBtn.setStyle("-fx-padding: 2 4;");
                deleteBtn.getStyleClass().add("btn-icon");
                FontIcon delIcon = new FontIcon(MaterialDesignD.DELETE_OUTLINE);
                delIcon.setIconSize(18);
                delIcon.setIconColor(Color.web("#F44336"));
                deleteBtn.setGraphic(delIcon);
                timeLabelLocal.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 13px;");
                timeLabelLocal.setMinWidth(60);
                timeLabelLocal.setAlignment(Pos.CENTER);
                container.setAlignment(Pos.CENTER_RIGHT);
                container.getChildren().addAll(playPauseBtn, timeLabelLocal, deleteBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Task sub = getTableView().getItems().get(getIndex());
                    int taskId = sub.getId();
                    long elapsed = taskElapsedMillis.getOrDefault(taskId, (long) sub.getDurationReal() * 1000);
                    timeLabelLocal.setText(formatElapsed(elapsed));
                    
                    boolean isDone = "DONE".equals(sub.getStatus());
                    boolean running = isTaskTimerRunning(taskId);
                    updateIcon(running);

                    playPauseBtn.setDisable(isDone);
                    timeLabelLocal.setOpacity(isDone ? 0.4 : 1.0);

                    playPauseBtn.setOnAction(e -> {
                        if (isTaskTimerRunning(taskId)) {
                            pauseTaskTimerLocal(sub, timeLabelLocal);
                        } else {
                            startTaskTimerLocal(sub, timeLabelLocal);
                        }
                    });

                    deleteBtn.setOnAction(e -> {
                        stopTaskTimerLocal(taskId);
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

        subTaskTable.setItems(subTasks);
    }

    private void checkAndAutoMarkParentDone(Integer parentId) {
        if (parentId == null) return;
        List<Task> subs = taskDAO.getSubTasks(parentId);
        boolean allDone = !subs.isEmpty() && subs.stream().allMatch(t -> "DONE".equals(t.getStatus()));
        
        Task parent = taskDAO.getTaskById(parentId);
        if (parent == null) return;

        if (allDone) {
            if (!"DONE".equals(parent.getStatus())) {
                parent.setStatus("DONE");
                taskDAO.updateTask(parent);
                stopTaskTimerLocal(parent.getId());
                if (currentSession != null) loadSessionTasks(currentSession.getId());
            }
        } else {
            // Uncheck parent if at least one subtask is not DONE
            if ("DONE".equals(parent.getStatus())) {
                parent.setStatus("TODO");
                taskDAO.updateTask(parent);
                if (currentSession != null) loadSessionTasks(currentSession.getId());
            }
        }
    }

    private String formatElapsed(long millis) {
        long totalSecs = millis / 1000;
        long hours = totalSecs / 3600;
        long mins = (totalSecs % 3600) / 60;
        long secs = totalSecs % 60;
        if (hours > 0) return String.format("%d:%02d:%02d", hours, mins, secs);
        return String.format("%02d:%02d", mins, secs);
    }

    private boolean isTaskTimerRunning(int taskId) {
        Timeline tl = taskTimelines.get(taskId);
        return tl != null && tl.getStatus() == Animation.Status.RUNNING;
    }

    private void startTaskTimerLocal(Task task, Label timeLabel) {
        int taskId = task.getId();
        if (!taskElapsedMillis.containsKey(taskId)) {
            taskElapsedMillis.put(taskId, (long) task.getDurationReal() * 1000);
        }
        if (taskTimelines.containsKey(taskId)) {
            taskTimelines.get(taskId).play();
        } else {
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
        }
        task.setStatus("IN_PROGRESS");
        taskDAO.updateTask(task);
    }

    private void pauseTaskTimerLocal(Task task, Label timeLabel) {
        int taskId = task.getId();
        Timeline tl = taskTimelines.get(taskId);
        if (tl != null) tl.pause();
        loadSessionTasks(currentSession.getId());
    }

    private void stopTaskTimerLocal(int taskId) {
        Timeline tl = taskTimelines.get(taskId);
        if (tl != null) {
            tl.stop();
            taskTimelines.remove(taskId);
        }
    }

    private void setupClock() {
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");

        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            LocalDateTime now = LocalDateTime.now();
            String dateStr = now.format(dateFmt);
            String timeStr = now.format(timeFmt);
            
            headerDateLabel.setText(dateStr);
            headerTimeLabel.setText(timeStr);
            activeHeaderDateLabel.setText(dateStr);
            activeHeaderTimeLabel.setText(timeStr);
        }));
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();
    }

    private void loadSessions() {
        sessionsContainer.getChildren().clear();
        List<Session> allSessions = sessionDAO.getAllSessions();
        for (Session s : allSessions) {
            HBox sessionRow = new HBox(10);
            sessionRow.setAlignment(Pos.CENTER);
            sessionRow.setPrefWidth(450);
            sessionRow.setStyle("-fx-padding: 5;");

            Button btn = new Button(s.getName());
            btn.setPrefWidth(350);
            btn.getStyleClass().add("session-card-btn");
            btn.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 15; -fx-font-size: 16px; -fx-cursor: hand; -fx-text-alignment: left;");
            btn.setAlignment(Pos.CENTER_LEFT);
            btn.setOnAction(e -> showActiveView(s));

            Button deleteBtn = new Button();
            deleteBtn.getStyleClass().add("btn-icon");
            FontIcon delIcon = new FontIcon(MaterialDesignD.DELETE_OUTLINE);
            delIcon.setIconSize(24);
            delIcon.setIconColor(Color.web("#F44336"));
            deleteBtn.setGraphic(delIcon);
            deleteBtn.setTooltip(new Tooltip("Supprimer cette session"));
            deleteBtn.setOnAction(e -> {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Supprimer la session");
                alert.setHeaderText("Supprimer '" + s.getName() + "' ?");
                alert.setContentText("Cette action est irréversible et supprimera toutes les associations de tâches.");
                alert.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        sessionDAO.deleteSession(s.getId());
                        loadSessions();
                    }
                });
            });

            sessionRow.getChildren().addAll(btn, deleteBtn);
            sessionsContainer.getChildren().add(sessionRow);
        }
    }

    @FXML
    public void showSelectionView() {
        selectionView.setVisible(true);
        selectionView.setManaged(true);
        activeView.setVisible(false);
        activeView.setManaged(false);
        currentSession = null;
    }

    private void showActiveView(Session session) {
        currentSession = session;
        selectionView.setVisible(false);
        selectionView.setManaged(false);
        activeView.setVisible(true);
        activeView.setManaged(true);
        loadSessionTasks(session.getId());
    }

    private void loadSessionTasks(int sessionId) {
        currentSessionTasks.setAll(taskDAO.getTasksBySession(sessionId));
        for (Task t : currentSessionTasks) {
            if (!taskElapsedMillis.containsKey(t.getId())) {
                taskElapsedMillis.put(t.getId(), (long) t.getDurationReal() * 1000);
            }
        }
        sessionTasksTable.setItems(currentSessionTasks);
    }

    @FXML
    public void createSession() {
        if (sessionNameField.getText().isEmpty()) return;
        Session session = new Session();
        session.setName(sessionNameField.getText());
        try {
            session.setPlannedDuration(Integer.parseInt(durationField.getText()));
        } catch (Exception e) {
            session.setPlannedDuration(60);
        }
        sessionDAO.insertSession(session);
        loadSessions();
        sessionNameField.clear();
        durationField.clear();
    }

    @FXML public void sortByEntryOrder() { loadSessionTasks(currentSession.getId()); }
    
    @FXML 
    public void sortByEisenhower() {
        if (currentSessionTasks.isEmpty()) return;
        FXCollections.sort(currentSessionTasks, (a, b) -> {
            int scoreA = a.getEisenhowerScore();
            int scoreB = b.getEisenhowerScore();
            int scoreCompare = Integer.compare(scoreB, scoreA);
            if (scoreCompare != 0) return scoreCompare;
            int impCompare = Integer.compare(b.getImportance(), a.getImportance());
            if (impCompare != 0) return impCompare;
            return Integer.compare(b.getUrgency(), a.getUrgency());
        });
        sessionTasksTable.refresh();
        NotificationService.showNotification("Tri terminé", "Priorité Eisenhower appliquée");
    }

    @FXML 
    public void showAddTaskPopup() {
        if (currentSession == null) {
            NotificationService.showNotification("Erreur", "Sélectionnez d'abord une session.");
            return;
        }

        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/monitoring/fxml/AddTaskDialog.fxml"));
            javafx.scene.Parent root = loader.load();
            AddTaskDialogController controller = loader.getController();
            Stage stage = new Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Nouvelle Tâche");
            stage.setScene(new javafx.scene.Scene(root));
            Stage mainStage = (Stage) selectionView.getScene().getWindow();
            stage.initOwner(mainStage);
            stage.showAndWait();
            
            if (controller.isConfirmed()) {
                Task newTask = controller.getTask();
                taskDAO.insertTask(newTask);
                sessionDAO.addTaskToSession(currentSession.getId(), newTask.getId(), currentSessionTasks.size() + 1);
                loadSessionTasks(currentSession.getId());
                NotificationService.showNotification("Succès", "Tâche ajoutée à la session.");
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    @FXML 
    public void showAddObjectivePopup() { 
        if (currentSession == null) return;
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/monitoring/fxml/FixSessionObjectiveDialog.fxml"));
            javafx.scene.Parent root = loader.load();
            FixSessionObjectiveDialogController controller = loader.getController();
            controller.setSessionTasks(currentSessionTasks);
            Stage stage = new Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Nouvel Objectif de Session");
            stage.setScene(new javafx.scene.Scene(root));
            Stage mainStage = (Stage) selectionView.getScene().getWindow();
            stage.initOwner(mainStage);
            stage.showAndWait();
            if (controller.isConfirmed()) {
                NotificationService.showNotification("Succès", "Objectif créé.");
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    @FXML 
    public void showTodoListPopup() { 
        if (currentSession == null) return;
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/monitoring/fxml/TaskSelectorDialog.fxml"));
            javafx.scene.Parent root = loader.load();
            TaskSelectorDialogController controller = loader.getController();
            List<Task> backlog = taskDAO.getAllTasks();
            List<Task> filtered = backlog.stream().filter(t -> !"DONE".equals(t.getStatus())).collect(java.util.stream.Collectors.toList());
            if (filtered.isEmpty()) {
                NotificationService.showNotification("Info", "TodoList vide.");
                return;
            }
            controller.setAvailableTasks(filtered);
            Stage stage = new Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Importer depuis la TodoList");
            stage.setScene(new javafx.scene.Scene(root));
            Stage mainStage = (Stage) selectionView.getScene().getWindow();
            stage.initOwner(mainStage);
            stage.showAndWait();
            if (controller.isConfirmed()) {
                List<Task> selected = controller.getConfirmedTasks();
                int order = currentSessionTasks.size() + 1;
                for (Task t : selected) {
                    sessionDAO.addTaskToSession(currentSession.getId(), t.getId(), order++);
                }
                loadSessionTasks(currentSession.getId());
                NotificationService.showNotification("Succès", selected.size() + " tâches importées.");
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    private void loadSubTasks(int parentId) {
        subTasks.setAll(taskDAO.getSubTasks(parentId));
        subTaskTable.setItems(subTasks);
        for (Task t : subTasks) {
            if (!taskElapsedMillis.containsKey(t.getId())) {
                taskElapsedMillis.put(t.getId(), (long) t.getDurationReal() * 1000);
            }
        }
    }

    @FXML
    public void addSubTask() {
        Task activeTaskForSub = sessionTasksTable.getSelectionModel().getSelectedItem();
        if (activeTaskForSub == null || subTaskTitleField.getText().isEmpty()) return;
        Task sub = new Task();
        sub.setTitle(subTaskTitleField.getText());
        sub.setParentId(activeTaskForSub.getId());
        sub.setImportance(activeTaskForSub.getImportance());
        sub.setUrgency(activeTaskForSub.getUrgency());
        taskDAO.insertTask(sub);
        loadSubTasks(activeTaskForSub.getId());
        subTaskTitleField.clear();
    }

    @FXML
    public void toggleFocus() {
        Stage stage = (Stage) sessionsContainer.getScene().getWindow();
        stage.setFullScreen(!stage.isFullScreen());
    }
}
