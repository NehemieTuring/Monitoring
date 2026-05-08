package com.monitoring.services;

import com.monitoring.model.Task;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class SessionService {
    private static final ObjectProperty<Task> activeTask = new SimpleObjectProperty<>(null);

    public static Task getActiveTask() { return activeTask.get(); }
    public static void setActiveTask(Task task) { activeTask.set(task); }
    public static ObjectProperty<Task> activeTaskProperty() { return activeTask; }
}
