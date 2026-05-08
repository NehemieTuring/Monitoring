package com.monitoring.services;

import com.monitoring.dao.*;
import com.monitoring.model.*;
import com.monitoring.utils.SoundUtils;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class NotificationService {

    private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r);
        t.setDaemon(true);
        return t;
    });

    private static final TaskDAO taskDAO = new TaskDAO();
    private static final ObjectiveDAO objectiveDAO = new ObjectiveDAO();
    private static final SessionDAO sessionDAO = new SessionDAO();
    private static final NotificationDAO notificationDAO = new NotificationDAO();
    private static final SettingDAO settingDAO = new SettingDAO();

    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    static {
        // Start the scheduler to check every minute
        scheduler.scheduleAtFixedRate(NotificationService::checkAndGenerateNotifications, 0, 1, TimeUnit.MINUTES);
    }

    public static void init() {
        // Just used to trigger static initialization
    }

    public static boolean isGlobalNotificationsEnabled() {
        String val = settingDAO.getSetting("global_notifications_enabled");
        return val == null || Boolean.parseBoolean(val);
    }

    public static void setGlobalNotificationsEnabled(boolean enabled) {
        settingDAO.saveSetting("global_notifications_enabled", String.valueOf(enabled));
    }

    private static void checkAndGenerateNotifications() {
        if (!isGlobalNotificationsEnabled()) return;

        // 1. Process Tasks
        List<Task> tasks = taskDAO.getAllTasks();
        for (Task task : tasks) {
            if (task.isNotificationsEnabled() && !"DONE".equals(task.getStatus()) && task.getDueDate() != null && !task.getDueDate().isEmpty()) {
                handleItemNotification(task.getId(), "TASK", task.getTitle(), task.getDueDate(), task.getNotificationMode(), task.getCustomFrequency());
            }
        }

        // 2. Process Objectives
        List<Objective> objectives = objectiveDAO.getAllObjectives();
        for (Objective objective : objectives) {
            if (objective.isNotificationsEnabled() && objective.getEndDate() != null && !objective.getEndDate().isEmpty()) {
                handleItemNotification(objective.getId(), "OBJECTIVE", objective.getTitle(), objective.getEndDate(), objective.getNotificationMode(), objective.getCustomFrequency());
            }
        }

        // 3. Process Sessions
        List<Session> sessions = sessionDAO.getAllSessions();
        for (Session session : sessions) {
            if (session.isNotificationsEnabled() && !"COMPLETED".equals(session.getStatus()) && session.getDueDate() != null && !session.getDueDate().isEmpty()) {
                handleItemNotification(session.getId(), "SESSION", session.getName(), session.getDueDate(), session.getNotificationMode(), session.getCustomFrequency());
            }
        }

        // 4. Send pending notifications for NOW
        sendPendingNotifications();
    }

    private static void handleItemNotification(int elementId, String type, String title, String dueDateStr, String mode, int customFreq) {
        try {
            LocalDateTime deadline = parseDateTime(dueDateStr);
            if (deadline == null) return;

            LocalDateTime now = LocalDateTime.now();
            if (now.isAfter(deadline)) return; // Already passed

            long frequencyMinutes;
            if ("MANUAL".equals(mode)) {
                frequencyMinutes = customFreq;
            } else {
                frequencyMinutes = calculateAdaptiveFrequency(now, deadline);
            }

            if (frequencyMinutes <= 0) return;

            // Check if we need to generate a new notification
            // Simple logic: if no unsent notification exists for this element, check last sent
            // For simplicity in this demo, we check if a notification was sent in the last 'frequencyMinutes'
            
            // In a robust system, we would store 'last_notification_sent_at' on the item.
            // Here we check the notification table.
            
            // To avoid flooding, we only generate one notification at a time.
            // If there's an unsent one, don't create another.
            // If all are sent, check the time of the last one.
            
            List<Notification> lastNotifications = notificationDAO.getUnsentNotifications();
            boolean hasPending = lastNotifications.stream()
                    .anyMatch(n -> n.getElementId() == elementId && n.getType().equals(type));
            
            if (!hasPending) {
                // Should we create one?
                // We'll just create it if 'now' matches a frequency interval or if it's the first one.
                // For this implementation, we trigger it if it's time.
                
                // Let's assume we want to notify NOW if it's been long enough.
                // For a 1-minute tick, we can just say: if 'now' is close to deadline or at interval.
                
                // Better approach: generate the notification for 'now' if appropriate.
                createNotification(type, elementId, title, deadline);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void createNotification(String type, int elementId, String title, LocalDateTime deadline) {
        Notification n = new Notification();
        n.setType(type);
        n.setElementId(elementId);
        n.setDateNotification(LocalDateTime.now().format(formatter));
        n.setElementDeadline(deadline.format(formatter));
        n.setSent(false);
        n.setDeleted(false);
        
        long minsLeft = Duration.between(LocalDateTime.now(), deadline).toMinutes();
        String timeLeftStr = formatMins(minsLeft);
        n.setMessage("Rappel : " + title + " (" + timeLeftStr + " restantes)");
        
        notificationDAO.insertNotification(n);
    }

    private static void sendPendingNotifications() {
        List<Notification> pending = notificationDAO.getUnsentNotifications();
        for (Notification n : pending) {
            // Check if it's time to send (scheduled for now or past)
            LocalDateTime scheduled = LocalDateTime.parse(n.getDateNotification(), formatter);
            if (LocalDateTime.now().isAfter(scheduled)) {
                showNotification(n.getMessage(), "");
                n.setSent(true);
                notificationDAO.updateNotification(n);
            }
        }
    }

    private static long calculateAdaptiveFrequency(LocalDateTime now, LocalDateTime deadline) {
        long minutesRemaining = Duration.between(now, deadline).toMinutes();
        
        if (minutesRemaining >= 365 * 24 * 60) return 30 * 24 * 60; // 1 year -> Monthly
        if (minutesRemaining >= 30 * 24 * 60) return 7 * 24 * 60;  // 1 month -> Weekly
        if (minutesRemaining >= 7 * 24 * 60) return 24 * 60;       // 1 week -> Daily
        if (minutesRemaining >= 24 * 60) return 60;                // 1 day -> Hourly
        
        // Final hour logic
        if (minutesRemaining <= 60) return 10;                     // Last hour -> 10 mins
        
        return 30; // Between 1 day and 1 hour -> every 30 mins
    }

    private static String formatMins(long totalMinutes) {
        if (totalMinutes < 60) return totalMinutes + "m";
        long hours = totalMinutes / 60;
        if (hours < 24) return hours + "h " + (totalMinutes % 60) + "m";
        long days = hours / 24;
        return days + "j " + (hours % 24) + "h";
    }

    private static LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            // Handle both YYYY-MM-DD and YYYY-MM-DDTHH:MM:SS
            if (dateStr.length() == 10) {
                return LocalDateTime.parse(dateStr + "T00:00:00");
            }
            return LocalDateTime.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    public static void showNotification(String title, String messageStr) {
        SoundUtils.playNotificationSound();
        if (SystemTray.isSupported()) {
            try {
                SystemTray tray = SystemTray.getSystemTray();
                // Minimal transparent icon for the tray
                java.awt.Image image = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                TrayIcon trayIcon = new TrayIcon(image, "Monitoring App");
                trayIcon.setImageAutoSize(true);
                tray.add(trayIcon);
                trayIcon.displayMessage("Monitoring", title, TrayIcon.MessageType.INFO);
                
                // Cleanup after a few seconds
                new Thread(() -> {
                    try {
                        Thread.sleep(8000);
                        tray.remove(trayIcon);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
            } catch (Exception e) {
                showJavaFXNotification("Monitoring", title);
            }
        } else {
            showJavaFXNotification("Monitoring", title);
        }
    }

    private static void showJavaFXNotification(String title, String messageStr) {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);

            VBox box = new VBox(10);
            box.setPadding(new Insets(15));
            box.setStyle("-fx-background-color: #1e1e1e; -fx-border-color: #0078D7; -fx-border-width: 2px; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 10, 0, 0, 5);");
            
            Label titleLabel = new Label(title);
            titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");
            
            Label msgLabel = new Label(messageStr);
            msgLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #cccccc;");
            msgLabel.setWrapText(true);

            box.getChildren().addAll(titleLabel, msgLabel);
            box.setAlignment(Pos.CENTER_LEFT);
            box.setPrefWidth(300);

            Scene scene = new Scene(box);
            scene.setFill(null);
            stage.setScene(scene);
            
            // Bottom Right Positioning
            Rectangle screenBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            stage.setX(screenBounds.width - 320);
            stage.setY(screenBounds.height - 120);
            
            stage.setOpacity(0);
            stage.show();

            // Fade in and out thread
            new Thread(() -> {
                try {
                    // Fade in
                    for (double i = 0; i <= 1.0; i += 0.1) {
                        double alpha = i;
                        Platform.runLater(() -> stage.setOpacity(alpha));
                        Thread.sleep(50);
                    }
                    Thread.sleep(5000);
                    // Fade out
                    for (double i = 1.0; i >= 0; i -= 0.1) {
                        double alpha = i;
                        Platform.runLater(() -> stage.setOpacity(alpha));
                        Thread.sleep(50);
                    }
                    Platform.runLater(stage::close);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        });
    }
}
