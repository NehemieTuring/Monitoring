package com.monitoring.controller;

import com.monitoring.dao.NotificationDAO;
import com.monitoring.model.Notification;
import com.monitoring.services.NotificationService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationsController {

    @FXML private ToggleButton toggleGlobal;
    @FXML private ComboBox<String> comboSort;
    @FXML private ComboBox<String> comboMode;
    @FXML private Spinner<Integer> spinnerFreq;
    @FXML private Label lblCount;

    @FXML private TableView<Notification> tableNotifications;
    @FXML private TableColumn<Notification, String> colDate;
    @FXML private TableColumn<Notification, String> colType;
    @FXML private TableColumn<Notification, String> colMessage;
    @FXML private TableColumn<Notification, String> colSent;
    @FXML private TableColumn<Notification, Void> colAction;

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final ObservableList<Notification> notificationData = FXCollections.observableArrayList();
    private static final DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        toggleGlobal.setSelected(NotificationService.isGlobalNotificationsEnabled());
        toggleGlobal.selectedProperty().addListener((obs, oldVal, newVal) -> {
            NotificationService.setGlobalNotificationsEnabled(newVal);
            toggleGlobal.setText(newVal ? "Notifications Activees" : "Notifications Desactivees");
        });
        toggleGlobal.setText(toggleGlobal.isSelected() ? "Notifications Activees" : "Notifications Desactivees");

        comboSort.setItems(FXCollections.observableArrayList("Ordre d'arrivée (Pile)", "Échéance la plus proche"));
        comboSort.getSelectionModel().select(0);
        comboSort.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> sortAndShow());

        comboMode.setItems(FXCollections.observableArrayList("AUTOMATIQUE (Intelligent)", "MANUEL (Fréquence fixe)"));
        comboMode.getSelectionModel().select(0);
        
        spinnerFreq.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1440, 60));
        spinnerFreq.disableProperty().bind(comboMode.getSelectionModel().selectedIndexProperty().isEqualTo(0));

        setupTable();
        loadNotifications();
    }

    private void setupTable() {
        colDate.setCellValueFactory(cellData -> {
            try {
                LocalDateTime ldt = LocalDateTime.parse(cellData.getValue().getDateNotification());
                return new SimpleStringProperty(ldt.format(displayFormatter));
            } catch (Exception e) {
                return cellData.getValue().dateNotificationProperty();
            }
        });
        
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colMessage.setCellValueFactory(new PropertyValueFactory<>("message"));
        
        colSent.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(cellData.getValue().isSent() ? "Envoyée" : "En attente");
        });

        colAction.setCellFactory(column -> new TableCell<Notification, Void>() {
            private final Button goToBtn = new Button();
            private final Button deleteBtn = new Button();
            private final HBox container = new HBox(5);
            
            {
                FontIcon showIcon = new FontIcon("mdi2e-eye-outline");
                showIcon.setIconSize(16);
                goToBtn.setGraphic(showIcon);
                goToBtn.getStyleClass().add("btn-icon-primary");
                goToBtn.setTooltip(new Tooltip("Voir la source"));
                goToBtn.setOnAction(event -> {
                    Notification n = getTableView().getItems().get(getIndex());
                    handleGoToSource(n);
                });

                FontIcon delIcon = new FontIcon("mdi2t-trash-can-outline");
                delIcon.setIconSize(16);
                deleteBtn.setGraphic(delIcon);
                deleteBtn.getStyleClass().add("btn-icon-danger");
                deleteBtn.setTooltip(new Tooltip("Supprimer"));
                deleteBtn.setOnAction(event -> {
                    Notification n = getTableView().getItems().get(getIndex());
                    handleDelete(n);
                });
                
                container.getChildren().addAll(goToBtn, deleteBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(container);
                }
            }
        });

        tableNotifications.setRowFactory(tv -> {
            TableRow<Notification> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    handleGoToSource(row.getItem());
                }
            });
            return row;
        });

        tableNotifications.setItems(notificationData);
    }

    private void handleGoToSource(Notification n) {
        MainController main = MainController.getInstance();
        if (main == null) return;

        if ("TASK".equals(n.getType())) {
            Object controller = main.showTodoList();
            if (controller instanceof TodoListController) {
                ((TodoListController) controller).selectTaskById(n.getElementId());
            }
        } else if ("OBJECTIVE".equals(n.getType())) {
            Object controller = main.showObjectives();
            if (controller instanceof ObjectivesController) {
                ((ObjectivesController) controller).selectObjectiveById(n.getElementId());
            }
        } else if ("SESSION".equals(n.getType())) {
            main.showSessions();
        }
    }

    private void loadNotifications() {
        List<Notification> list = notificationDAO.getAllNotifications();
        notificationData.setAll(list);
        sortAndShow();
    }

    private void sortAndShow() {
        String mode = comboSort.getSelectionModel().getSelectedItem();
        if ("Ordre d'arrivée (Pile)".equals(mode)) {
            // Sort by creation date DESC (Newest at top) or ASC? 
            // The user says "first at the bottom", so newest at top.
            FXCollections.sort(notificationData, (a, b) -> b.getDateNotification().compareTo(a.getDateNotification()));
        } else {
            // Sort by element deadline ASC (nearest first)
            FXCollections.sort(notificationData, (a, b) -> {
                String d1 = a.getElementDeadline();
                String d2 = b.getElementDeadline();
                if (d1 == null && d2 == null) return 0;
                if (d1 == null) return 1;
                if (d2 == null) return -1;
                if (d1.isEmpty() && d2.isEmpty()) return 0;
                if (d1.isEmpty()) return 1;
                if (d2.isEmpty()) return -1;
                return d1.compareTo(d2);
            });
        }
        tableNotifications.refresh();
        lblCount.setText(notificationData.size() + " notification(s)");
    }

    @FXML
    private void handleDeleteAll() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer toutes les notifications ?", ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                notificationDAO.deleteAllNotifications();
                loadNotifications();
            }
        });
    }

    @FXML
    private void handleDelete(Notification n) {
        n.setDeleted(true);
        notificationDAO.updateNotification(n);
        notificationData.remove(n);
        lblCount.setText(notificationData.size() + " notification(s)");
    }

    @FXML
    private void handleRefresh() {
        loadNotifications();
    }
}
