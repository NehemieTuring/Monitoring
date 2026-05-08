package com.monitoring.dao;

import com.monitoring.model.Notification;
import com.monitoring.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public List<Notification> getAllNotifications() {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM notifications WHERE deleted = 0 ORDER BY date_notification DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notifications;
    }

    public List<Notification> getUnsentNotifications() {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM notifications WHERE sent = 0 AND deleted = 0 ORDER BY date_notification ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notifications;
    }

    public void insertNotification(Notification notification) {
        String query = "INSERT INTO notifications (type, element_id, date_notification, element_deadline, message, sent, deleted) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, notification.getType());
            pstmt.setInt(2, notification.getElementId());
            pstmt.setString(3, notification.getDateNotification());
            pstmt.setString(4, notification.getElementDeadline());
            pstmt.setString(5, notification.getMessage());
            pstmt.setInt(6, notification.isSent() ? 1 : 0);
            pstmt.setInt(7, notification.isDeleted() ? 1 : 0);
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                notification.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateNotification(Notification notification) {
        String query = "UPDATE notifications SET sent = ?, deleted = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, notification.isSent() ? 1 : 0);
            pstmt.setInt(2, notification.isDeleted() ? 1 : 0);
            pstmt.setInt(3, notification.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteNotificationsByElement(String type, int elementId) {
        String query = "UPDATE notifications SET deleted = 1 WHERE type = ? AND element_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, type);
            pstmt.setInt(2, elementId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteAllNotifications() {
        String query = "UPDATE notifications SET deleted = 1";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(query);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setType(rs.getString("type"));
        n.setElementId(rs.getInt("element_id"));
        n.setDateNotification(rs.getString("date_notification"));
        String deadline = rs.getString("element_deadline");
        n.setElementDeadline(deadline != null ? deadline : "");
        n.setMessage(rs.getString("message"));
        n.setSent(rs.getInt("sent") == 1);
        n.setDeleted(rs.getInt("deleted") == 1);
        return n;
    }
}
