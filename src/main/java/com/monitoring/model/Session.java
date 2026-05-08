package com.monitoring.model;

import javafx.beans.property.*;

public class Session {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty name = new SimpleStringProperty("");
    private final IntegerProperty plannedDuration = new SimpleIntegerProperty(0); // in minutes
    private final IntegerProperty realDuration = new SimpleIntegerProperty(0); // in seconds
    private final StringProperty status = new SimpleStringProperty("PLANNED"); // PLANNED, ACTIVE, PAUSED, COMPLETED
    private final StringProperty createdAt = new SimpleStringProperty("");
    private final StringProperty dueDate = new SimpleStringProperty("");
    private final BooleanProperty notificationsEnabled = new SimpleBooleanProperty(true);
    private final StringProperty notificationMode = new SimpleStringProperty("AUTO");
    private final IntegerProperty customFrequency = new SimpleIntegerProperty(60);

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }
    public StringProperty nameProperty() { return name; }

    public int getPlannedDuration() { return plannedDuration.get(); }
    public void setPlannedDuration(int plannedDuration) { this.plannedDuration.set(plannedDuration); }
    public IntegerProperty plannedDurationProperty() { return plannedDuration; }

    public int getRealDuration() { return realDuration.get(); }
    public void setRealDuration(int realDuration) { this.realDuration.set(realDuration); }
    public IntegerProperty realDurationProperty() { return realDuration; }

    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
    public StringProperty statusProperty() { return status; }

    public String getCreatedAt() { return createdAt.get(); }
    public void setCreatedAt(String createdAt) { this.createdAt.set(createdAt); }
    public StringProperty createdAtProperty() { return createdAt; }

    public String getDueDate() { return dueDate.get(); }
    public void setDueDate(String date) { this.dueDate.set(date); }
    public StringProperty dueDateProperty() { return dueDate; }

    public boolean isNotificationsEnabled() { return notificationsEnabled.get(); }
    public void setNotificationsEnabled(boolean enabled) { this.notificationsEnabled.set(enabled); }
    public BooleanProperty notificationsEnabledProperty() { return notificationsEnabled; }

    public String getNotificationMode() { return notificationMode.get(); }
    public void setNotificationMode(String mode) { this.notificationMode.set(mode); }
    public StringProperty notificationModeProperty() { return notificationMode; }

    public int getCustomFrequency() { return customFrequency.get(); }
    public void setCustomFrequency(int frequency) { this.customFrequency.set(frequency); }
    public IntegerProperty customFrequencyProperty() { return customFrequency; }

    @Override
    public String toString() {
        return getName() + " (" + getStatus() + ")";
    }
}
