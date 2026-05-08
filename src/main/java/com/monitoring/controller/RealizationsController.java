package com.monitoring.controller;

import com.monitoring.dao.RealizationDAO;
import com.monitoring.model.Realization;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign2.MaterialDesignD;

public class RealizationsController {

    @FXML private TableView<Realization> realizationTable;
    @FXML private TableColumn<Realization, String> titleCol;
    @FXML private TableColumn<Realization, String> descriptionCol;
    @FXML private TableColumn<Realization, String> dateCol;
    @FXML private TableColumn<Realization, Void> actionCol;

    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;

    private final RealizationDAO realizationDAO = new RealizationDAO();
    private final ObservableList<Realization> realizationList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dateRealization"));

        setupActionColumn();
        loadRealizations();
    }

    private void setupActionColumn() {
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button();
            private final HBox container = new HBox(deleteBtn);

            {
                FontIcon delIcon = new FontIcon(MaterialDesignD.DELETE_OUTLINE);
                delIcon.setIconSize(18);
                delIcon.setIconColor(Color.web("#F44336"));
                deleteBtn.setGraphic(delIcon);
                deleteBtn.getStyleClass().add("btn-icon");
                deleteBtn.setTooltip(new Tooltip("Supprimer"));
                container.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Realization realization = getTableView().getItems().get(getIndex());
                    deleteBtn.setOnAction(e -> {
                        realizationDAO.deleteRealization(realization.getId());
                        loadRealizations();
                    });
                    setGraphic(container);
                }
            }
        });
    }

    private void loadRealizations() {
        realizationList.setAll(realizationDAO.getAllRealizations());
        realizationTable.setItems(realizationList);
    }

    @FXML
    public void addRealization() {
        if (titleField.getText().isEmpty()) return;
        Realization realization = new Realization();
        realization.setTitle(titleField.getText());
        realization.setDescription(descriptionArea.getText());
        realizationDAO.insertRealization(realization);
        loadRealizations();
        clearFields();
    }

    private void clearFields() {
        titleField.clear();
        descriptionArea.clear();
    }
}
