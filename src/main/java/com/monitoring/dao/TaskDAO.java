package com.monitoring.dao;

import com.monitoring.model.Task;
import com.monitoring.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        String query = "SELECT * FROM tasks WHERE parent_id IS NULL ORDER BY status ASC, importance DESC, urgency DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public List<Task> getBacklogTasks() {
        List<Task> tasks = new ArrayList<>();
        String query = "SELECT * FROM tasks WHERE parent_id IS NULL AND id NOT IN (SELECT task_id FROM session_tasks) ORDER BY status ASC, importance DESC, urgency DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public List<Task> getTasksBySession(int sessionId) {
        List<Task> tasks = new ArrayList<>();
        String query = "SELECT t.* FROM tasks t JOIN session_tasks st ON t.id = st.task_id WHERE st.session_id = ? ORDER BY st.execution_order ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, sessionId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public List<Task> getSubTasks(int parentId) {
        List<Task> tasks = new ArrayList<>();
        String query = "SELECT * FROM tasks WHERE parent_id = ? ORDER BY status ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, parentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public List<Task> getTasksByObjective(int objectiveId) {
        List<Task> tasks = new ArrayList<>();
        String query = "SELECT * FROM tasks WHERE objective_id = ? ORDER BY status ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, objectiveId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public void insertTask(Task task) {

        String query = "INSERT INTO tasks (title, description, importance, urgency, duration_est, duration_real, due_date, parent_id, status, objective_id, notifications_enabled, notification_mode, custom_frequency) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setInt(3, task.getImportance());
            pstmt.setInt(4, task.getUrgency());
            pstmt.setInt(5, task.getDurationEst());
            pstmt.setInt(6, task.getDurationReal());
            pstmt.setString(7, task.getDueDate());
            if (task.getParentId() != null) {
                pstmt.setInt(8, task.getParentId());
            } else {
                pstmt.setNull(8, Types.INTEGER);
            }
            pstmt.setString(9, task.getStatus());
            if (task.getObjectiveId() != null) {
                pstmt.setInt(10, task.getObjectiveId());
            } else {
                pstmt.setNull(10, Types.INTEGER);
            }
            pstmt.setInt(11, task.isNotificationsEnabled() ? 1 : 0);
            pstmt.setString(12, task.getNotificationMode());
            pstmt.setInt(13, task.getCustomFrequency());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                task.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateTask(Task task) {
        String query = "UPDATE tasks SET title=?, description=?, importance=?, urgency=?, duration_est=?, duration_real=?, due_date=?, parent_id=?, status=?, objective_id=?, notifications_enabled=?, notification_mode=?, custom_frequency=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setInt(3, task.getImportance());
            pstmt.setInt(4, task.getUrgency());
            pstmt.setInt(5, task.getDurationEst());
            pstmt.setInt(6, task.getDurationReal());
            pstmt.setString(7, task.getDueDate());
            if (task.getParentId() != null) {
                pstmt.setInt(8, task.getParentId());
            } else {
                pstmt.setNull(8, Types.INTEGER);
            }
            pstmt.setString(9, task.getStatus());
            if (task.getObjectiveId() != null) {
                pstmt.setInt(10, task.getObjectiveId());
            } else {
                pstmt.setNull(10, Types.INTEGER);
            }
            pstmt.setInt(11, task.isNotificationsEnabled() ? 1 : 0);
            pstmt.setString(12, task.getNotificationMode());
            pstmt.setInt(13, task.getCustomFrequency());
            pstmt.setInt(14, task.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteTask(int id) {
        String query = "DELETE FROM tasks WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Task getTaskById(int id) {
        String query = "SELECT * FROM tasks WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToTask(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Task mapResultSetToTask(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setId(rs.getInt("id"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setImportance(rs.getInt("importance"));
        task.setUrgency(rs.getInt("urgency"));
        task.setDurationEst(rs.getInt("duration_est"));
        task.setDurationReal(rs.getInt("duration_real"));
        task.setDueDate(rs.getString("due_date"));
        int parentId = rs.getInt("parent_id");
        if (!rs.wasNull()) {
            task.setParentId(parentId);
        }
        task.setStatus(rs.getString("status"));
        task.setCreatedAt(rs.getString("created_at"));
        int objectiveId = rs.getInt("objective_id");
        if (!rs.wasNull()) {
            task.setObjectiveId(objectiveId);
        }
        task.setNotificationsEnabled(rs.getInt("notifications_enabled") == 1);
        task.setNotificationMode(rs.getString("notification_mode"));
        task.setCustomFrequency(rs.getInt("custom_frequency"));
        return task;
    }
}
