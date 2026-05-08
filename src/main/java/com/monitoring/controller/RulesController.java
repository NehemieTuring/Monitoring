package com.monitoring.controller;

import com.monitoring.dao.RuleDAO;
import com.monitoring.model.Rule;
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

public class RulesController {

    @FXML private TableView<Rule> ruleTable;
    @FXML private TableColumn<Rule, String> titleCol;
    @FXML private TableColumn<Rule, String> descriptionCol;
    @FXML private TableColumn<Rule, String> dateCol;
    @FXML private TableColumn<Rule, Void> actionCol;

    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;

    private final RuleDAO ruleDAO = new RuleDAO();
    private final ObservableList<Rule> ruleList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));

        setupActionColumn();
        loadRules();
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
                    Rule rule = getTableView().getItems().get(getIndex());
                    deleteBtn.setOnAction(e -> {
                        ruleDAO.deleteRule(rule.getId());
                        loadRules();
                    });
                    setGraphic(container);
                }
            }
        });
    }

    private void loadRules() {
        ruleList.setAll(ruleDAO.getAllRules());
        ruleTable.setItems(ruleList);
    }

    @FXML
    public void addRule() {
        if (titleField.getText().isEmpty()) return;
        Rule rule = new Rule();
        rule.setTitle(titleField.getText());
        rule.setDescription(descriptionArea.getText());
        ruleDAO.insertRule(rule);
        loadRules();
        clearFields();
    }

    private void clearFields() {
        titleField.clear();
        descriptionArea.clear();
    }
}
