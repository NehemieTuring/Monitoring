package com.monitoring.dao;

import com.monitoring.model.Objective;
import com.monitoring.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ObjectiveDAO {

    public List<Objective> getAllObjectives() {
        List<Objective> objectives = new ArrayList<>();
        String query = "SELECT * FROM objectives ORDER BY end_date ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                objectives.add(mapResultSetToObjective(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return objectives;
    }

    public int insertObjective(Objective objective) {
        String query = "INSERT INTO objectives (title, target_tasks_count, completed_tasks_count, start_date, end_date, notifications_enabled, notification_mode, custom_frequency) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, objective.getTitle());
            pstmt.setInt(2, objective.getTargetTasksCount());
            pstmt.setInt(3, objective.getCompletedTasksCount());
            pstmt.setString(4, objective.getStartDate());
            pstmt.setString(5, objective.getEndDate());
            pstmt.setInt(6, objective.isNotificationsEnabled() ? 1 : 0);
            pstmt.setString(7, objective.getNotificationMode());
            pstmt.setInt(8, objective.getCustomFrequency());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                objective.setId(rs.getInt(1));
                return objective.getId();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public void updateObjective(Objective objective) {
        String query = "UPDATE objectives SET title=?, target_tasks_count=?, completed_tasks_count=?, start_date=?, end_date=?, notifications_enabled=?, notification_mode=?, custom_frequency=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, objective.getTitle());
            pstmt.setInt(2, objective.getTargetTasksCount());
            pstmt.setInt(3, objective.getCompletedTasksCount());
            pstmt.setString(4, objective.getStartDate());
            pstmt.setString(5, objective.getEndDate());
            pstmt.setInt(6, objective.isNotificationsEnabled() ? 1 : 0);
            pstmt.setString(7, objective.getNotificationMode());
            pstmt.setInt(8, objective.getCustomFrequency());
            pstmt.setInt(9, objective.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void recalculateObjectiveStats(int objectiveId) {
        String countQuery = "SELECT COUNT(*) as total, SUM(CASE WHEN status='DONE' THEN 1 ELSE 0 END) as finished FROM tasks WHERE objective_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(countQuery)) {
            pstmt.setInt(1, objectiveId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int total = rs.getInt("total");
                int finished = rs.getInt("finished");
                String updateQuery = "UPDATE objectives SET target_tasks_count=?, completed_tasks_count=? WHERE id=?";
                try (PreparedStatement upstmt = conn.prepareStatement(updateQuery)) {
                    upstmt.setInt(1, total);
                    upstmt.setInt(2, finished);
                    upstmt.setInt(3, objectiveId);
                    upstmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteObjective(int id) {
        String query = "DELETE FROM objectives WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Objective mapResultSetToObjective(ResultSet rs) throws SQLException {
        Objective objective = new Objective();
        objective.setId(rs.getInt("id"));
        objective.setTitle(rs.getString("title"));
        objective.setTargetTasksCount(rs.getInt("target_tasks_count"));
        objective.setCompletedTasksCount(rs.getInt("completed_tasks_count"));
        objective.setStartDate(rs.getString("start_date"));
        objective.setEndDate(rs.getString("end_date"));
        objective.setNotificationsEnabled(rs.getInt("notifications_enabled") == 1);
        objective.setNotificationMode(rs.getString("notification_mode"));
        objective.setCustomFrequency(rs.getInt("custom_frequency"));
        return objective;
    }
}
