package com.monitoring.dao;

import com.monitoring.model.Realization;
import com.monitoring.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RealizationDAO {

    public List<Realization> getAllRealizations() {
        List<Realization> realizations = new ArrayList<>();
        String query = "SELECT * FROM realizations ORDER BY date_realization DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                realizations.add(mapResultSetToRealization(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return realizations;
    }

    public void insertRealization(Realization realization) {
        String query = "INSERT INTO realizations (title, description) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, realization.getTitle());
            pstmt.setString(2, realization.getDescription());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                realization.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateRealization(Realization realization) {
        String query = "UPDATE realizations SET title=?, description=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, realization.getTitle());
            pstmt.setString(2, realization.getDescription());
            pstmt.setInt(3, realization.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteRealization(int id) {
        String query = "DELETE FROM realizations WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Realization mapResultSetToRealization(ResultSet rs) throws SQLException {
        Realization realization = new Realization();
        realization.setId(rs.getInt("id"));
        realization.setTitle(rs.getString("title"));
        realization.setDescription(rs.getString("description"));
        realization.setDateRealization(rs.getString("date_realization"));
        return realization;
    }
}
