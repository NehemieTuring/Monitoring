package com.monitoring.dao;

import com.monitoring.model.Session;
import com.monitoring.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SessionDAO {

    public List<Session> getAllSessions() {
        List<Session> sessions = new ArrayList<>();
        String query = "SELECT * FROM sessions ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                sessions.add(mapResultSetToSession(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sessions;
    }

    public void insertSession(Session session) {
        String query = "INSERT INTO sessions (name, planned_duration, real_duration, status, due_date, notifications_enabled, notification_mode, custom_frequency) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, session.getName());
            pstmt.setInt(2, session.getPlannedDuration());
            pstmt.setInt(3, session.getRealDuration());
            pstmt.setString(4, session.getStatus());
            pstmt.setString(5, session.getDueDate());
            pstmt.setInt(6, session.isNotificationsEnabled() ? 1 : 0);
            pstmt.setString(7, session.getNotificationMode());
            pstmt.setInt(8, session.getCustomFrequency());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                session.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateSession(Session session) {
        String query = "UPDATE sessions SET name=?, planned_duration=?, real_duration=?, status=?, due_date=?, notifications_enabled=?, notification_mode=?, custom_frequency=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, session.getName());
            pstmt.setInt(2, session.getPlannedDuration());
            pstmt.setInt(3, session.getRealDuration());
            pstmt.setString(4, session.getStatus());
            pstmt.setString(5, session.getDueDate());
            pstmt.setInt(6, session.isNotificationsEnabled() ? 1 : 0);
            pstmt.setString(7, session.getNotificationMode());
            pstmt.setInt(8, session.getCustomFrequency());
            pstmt.setInt(9, session.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteSession(int id) {
        String query = "DELETE FROM sessions WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addTaskToSession(int sessionId, int taskId, int order) {
        String query = "INSERT INTO session_tasks (session_id, task_id, execution_order) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, sessionId);
            pstmt.setInt(2, taskId);
            pstmt.setInt(3, order);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void clearTasksFromSession(int sessionId) {
        String query = "DELETE FROM session_tasks WHERE session_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, sessionId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Session mapResultSetToSession(ResultSet rs) throws SQLException {
        Session session = new Session();
        session.setId(rs.getInt("id"));
        session.setName(rs.getString("name"));
        session.setPlannedDuration(rs.getInt("planned_duration"));
        session.setRealDuration(rs.getInt("real_duration"));
        session.setStatus(rs.getString("status"));
        session.setCreatedAt(rs.getString("created_at"));
        session.setDueDate(rs.getString("due_date"));
        session.setNotificationsEnabled(rs.getInt("notifications_enabled") == 1);
        session.setNotificationMode(rs.getString("notification_mode"));
        session.setCustomFrequency(rs.getInt("custom_frequency"));
        return session;
    }
}
