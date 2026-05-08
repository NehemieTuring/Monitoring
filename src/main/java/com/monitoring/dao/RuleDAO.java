package com.monitoring.dao;

import com.monitoring.model.Rule;
import com.monitoring.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RuleDAO {

    public List<Rule> getAllRules() {
        List<Rule> rules = new ArrayList<>();
        String query = "SELECT * FROM rules ORDER BY date_creation DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                rules.add(mapResultSetToRule(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rules;
    }

    public void insertRule(Rule rule) {
        String query = "INSERT INTO rules (title, description) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, rule.getTitle());
            pstmt.setString(2, rule.getDescription());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                rule.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateRule(Rule rule) {
        String query = "UPDATE rules SET title=?, description=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, rule.getTitle());
            pstmt.setString(2, rule.getDescription());
            pstmt.setInt(3, rule.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteRule(int id) {
        String query = "DELETE FROM rules WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Rule mapResultSetToRule(ResultSet rs) throws SQLException {
        Rule rule = new Rule();
        rule.setId(rs.getInt("id"));
        rule.setTitle(rs.getString("title"));
        rule.setDescription(rs.getString("description"));
        rule.setDateCreation(rs.getString("date_creation"));
        return rule;
    }
}
