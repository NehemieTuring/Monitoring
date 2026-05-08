package com.monitoring.model;

import javafx.beans.property.*;

public class Task {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty title = new SimpleStringProperty("");
    private final StringProperty description = new SimpleStringProperty("");
    private final IntegerProperty importance = new SimpleIntegerProperty(3);
    private final IntegerProperty urgency = new SimpleIntegerProperty(3);
    private final IntegerProperty durationEst = new SimpleIntegerProperty(0); // in minutes
    private final IntegerProperty durationReal = new SimpleIntegerProperty(0); // in seconds
    private final StringProperty dueDate = new SimpleStringProperty("");
    private final ObjectProperty<Integer> parentId = new SimpleObjectProperty<>(null);
    private final StringProperty status = new SimpleStringProperty("TODO"); // TODO, IN_PROGRESS, DONE
    private final ObjectProperty<Integer> objectiveId = new SimpleObjectProperty<>(null);
    private final StringProperty createdAt = new SimpleStringProperty("");
    private final BooleanProperty notificationsEnabled = new SimpleBooleanProperty(true);
    private final StringProperty notificationMode = new SimpleStringProperty("AUTO");
    private final IntegerProperty customFrequency = new SimpleIntegerProperty(60);

    // Score calculé : Eisenhower -> combine importance et urgence pour ordonner
    // Par ex: 10 * importance + urgency
    public int getEisenhowerScore() {
        return (importance.get() * 10) + urgency.get();
    }

    public String getImportanceText() {
        return switch (importance.get()) {
            case 1 -> "Pas important";
            case 2 -> "Moins important";
            case 3 -> "Important";
            case 4 -> "Très important";
            case 5 -> "Prioritaire";
            default -> "Moyen";
        };
    }

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    public String getTitle() { return title.get(); }
    public void setTitle(String title) { this.title.set(title); }
    public StringProperty titleProperty() { return title; }

    public String getDescription() { return description.get(); }
    public void setDescription(String description) { this.description.set(description); }
    public StringProperty descriptionProperty() { return description; }

    public int getImportance() { return importance.get(); }
    public void setImportance(int importance) { this.importance.set(importance); }
    public IntegerProperty importanceProperty() { return importance; }

    public int getUrgency() { return urgency.get(); }
    public void setUrgency(int urgency) { this.urgency.set(urgency); }
    public IntegerProperty urgencyProperty() { return urgency; }

    public int getDurationEst() { return durationEst.get(); }
    public void setDurationEst(int durationEst) { this.durationEst.set(durationEst); }
    public IntegerProperty durationEstProperty() { return durationEst; }

    public int getDurationReal() { return durationReal.get(); }
    public void setDurationReal(int durationReal) { this.durationReal.set(durationReal); }
    public IntegerProperty durationRealProperty() { return durationReal; }

    public String getDueDate() { return dueDate.get(); }
    public void setDueDate(String dueDate) { this.dueDate.set(dueDate); }
    public StringProperty dueDateProperty() { return dueDate; }

    public Integer getParentId() { return parentId.get(); }
    public void setParentId(Integer parentId) { this.parentId.set(parentId); }
    public ObjectProperty<Integer> parentIdProperty() { return parentId; }

    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
    public StringProperty statusProperty() { return status; }

    public String getCreatedAt() { return createdAt.get(); }
    public void setCreatedAt(String createdAt) { this.createdAt.set(createdAt); }
    public StringProperty createdAtProperty() { return createdAt; }

    public Integer getObjectiveId() { return objectiveId.get(); }
    public void setObjectiveId(Integer objectiveId) { this.objectiveId.set(objectiveId); }
    public ObjectProperty<Integer> objectiveIdProperty() { return objectiveId; }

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
        return getTitle();
    }
}
