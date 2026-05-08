package com.monitoring.model;

import javafx.beans.property.*;

public class Notification {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty type = new SimpleStringProperty(""); // TASK, OBJECTIVE, SESSION
    private final IntegerProperty elementId = new SimpleIntegerProperty();
    private final StringProperty dateNotification = new SimpleStringProperty("");
    private final BooleanProperty sent = new SimpleBooleanProperty(false);
    private final BooleanProperty deleted = new SimpleBooleanProperty(false);
    private final StringProperty message = new SimpleStringProperty("");
    private final StringProperty elementDeadline = new SimpleStringProperty("");

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    public String getType() { return type.get(); }
    public void setType(String type) { this.type.set(type); }
    public StringProperty typeProperty() { return type; }

    public int getElementId() { return elementId.get(); }
    public void setElementId(int elementId) { this.elementId.set(elementId); }
    public IntegerProperty elementIdProperty() { return elementId; }

    public String getDateNotification() { return dateNotification.get(); }
    public void setDateNotification(String dateNotification) { this.dateNotification.set(dateNotification); }
    public StringProperty dateNotificationProperty() { return dateNotification; }

    public boolean isSent() { return sent.get(); }
    public void setSent(boolean sent) { this.sent.set(sent); }
    public BooleanProperty sentProperty() { return sent; }

    public boolean isDeleted() { return deleted.get(); }
    public void setDeleted(boolean deleted) { this.deleted.set(deleted); }
    public BooleanProperty deletedProperty() { return deleted; }

    public String getMessage() { return message.get(); }
    public void setMessage(String message) { this.message.set(message); }
    public StringProperty messageProperty() { return message; }

    public String getElementDeadline() { return elementDeadline.get(); }
    public void setElementDeadline(String deadline) { this.elementDeadline.set(deadline); }
    public StringProperty elementDeadlineProperty() { return elementDeadline; }
}
