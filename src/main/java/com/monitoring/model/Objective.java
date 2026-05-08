package com.monitoring.model;

import javafx.beans.property.*;

public class Objective {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty title = new SimpleStringProperty("");
    private final IntegerProperty targetTasksCount = new SimpleIntegerProperty(0);
    private final IntegerProperty completedTasksCount = new SimpleIntegerProperty(0);
    private final StringProperty startDate = new SimpleStringProperty("");
    private final StringProperty endDate = new SimpleStringProperty("");
    private final BooleanProperty notificationsEnabled = new SimpleBooleanProperty(true);
    private final StringProperty notificationMode = new SimpleStringProperty("AUTO");
    private final IntegerProperty customFrequency = new SimpleIntegerProperty(60);

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    public String getTitle() { return title.get(); }
    public void setTitle(String title) { this.title.set(title); }
    public StringProperty titleProperty() { return title; }

    public int getTargetTasksCount() { return targetTasksCount.get(); }
    public void setTargetTasksCount(int count) { this.targetTasksCount.set(count); }
    public IntegerProperty targetTasksCountProperty() { return targetTasksCount; }

    public int getCompletedTasksCount() { return completedTasksCount.get(); }
    public void setCompletedTasksCount(int count) { this.completedTasksCount.set(count); }
    public IntegerProperty completedTasksCountProperty() { return completedTasksCount; }

    public String getStartDate() { return startDate.get(); }
    public void setStartDate(String date) { this.startDate.set(date); }
    public StringProperty startDateProperty() { return startDate; }

    public String getEndDate() { return endDate.get(); }
    public void setEndDate(String date) { this.endDate.set(date); }
    public StringProperty endDateProperty() { return endDate; }
    
    public double getProgress() {
        if (targetTasksCount.get() == 0) return 0;
        return (double) completedTasksCount.get() / targetTasksCount.get();
    }

    public boolean isNotificationsEnabled() { return notificationsEnabled.get(); }
    public void setNotificationsEnabled(boolean enabled) { this.notificationsEnabled.set(enabled); }
    public BooleanProperty notificationsEnabledProperty() { return notificationsEnabled; }

    public String getNotificationMode() { return notificationMode.get(); }
    public void setNotificationMode(String mode) { this.notificationMode.set(mode); }
    public StringProperty notificationModeProperty() { return notificationMode; }

    public int getCustomFrequency() { return customFrequency.get(); }
    public void setCustomFrequency(int frequency) { this.customFrequency.set(frequency); }
    public IntegerProperty customFrequencyProperty() { return customFrequency; }
}
