package com.monitoring.controller;

import com.monitoring.dao.ScheduleDAO;
import com.monitoring.model.ScheduleEntry;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;

import java.util.List;

public class ScheduleController {

    @FXML private TableView<ScheduleEntry> scheduleTable;
    @FXML private TableColumn<ScheduleEntry, String> hourCol;
    @FXML private TableColumn<ScheduleEntry, String> mondayCol;
    @FXML private TableColumn<ScheduleEntry, String> tuesdayCol;
    @FXML private TableColumn<ScheduleEntry, String> wednesdayCol;
    @FXML private TableColumn<ScheduleEntry, String> thursdayCol;
    @FXML private TableColumn<ScheduleEntry, String> fridayCol;
    @FXML private TableColumn<ScheduleEntry, String> saturdayCol;
    @FXML private TableColumn<ScheduleEntry, String> sundayCol;

    private ScheduleDAO scheduleDAO = new ScheduleDAO();
    private ObservableList<ScheduleEntry> scheduleData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        loadScheduleData();
    }

    private void setupTableColumns() {
        hourCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getHourFormatted()));
        
        setupDayColumn(mondayCol, "monday");
        setupDayColumn(tuesdayCol, "tuesday");
        setupDayColumn(wednesdayCol, "wednesday");
        setupDayColumn(thursdayCol, "thursday");
        setupDayColumn(fridayCol, "friday");
        setupDayColumn(saturdayCol, "saturday");
        setupDayColumn(sundayCol, "sunday");
    }

    private void setupDayColumn(TableColumn<ScheduleEntry, String> col, String property) {
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setCellFactory(TextFieldTableCell.forTableColumn());
        col.setOnEditCommit(event -> {
            ScheduleEntry entry = event.getRowValue();
            String newVal = event.getNewValue();
            
            switch (property) {
                case "monday" -> entry.setMonday(newVal);
                case "tuesday" -> entry.setTuesday(newVal);
                case "wednesday" -> entry.setWednesday(newVal);
                case "thursday" -> entry.setThursday(newVal);
                case "friday" -> entry.setFriday(newVal);
                case "saturday" -> entry.setSaturday(newVal);
                case "sunday" -> entry.setSunday(newVal);
            }
            
            scheduleDAO.updateEntry(entry);
        });
    }

    private void loadScheduleData() {
        List<ScheduleEntry> entries = scheduleDAO.getFullSchedule();
        scheduleData.setAll(entries);
        scheduleTable.setItems(scheduleData);
    }
}
