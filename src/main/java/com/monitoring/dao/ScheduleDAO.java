package com.monitoring.dao;

import com.monitoring.model.ScheduleEntry;
import com.monitoring.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAO {

    public List<ScheduleEntry> getFullSchedule() {
        List<ScheduleEntry> entries = new ArrayList<>();
        // Initialize with default empty rows for 24 hours
        for (int i = 0; i < 24; i++) {
            entries.add(new ScheduleEntry(i));
        }

        String query = "SELECT * FROM schedule ORDER BY hour ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                int hour = rs.getInt("hour");
                if (hour >= 0 && hour < 24) {
                    ScheduleEntry entry = entries.get(hour);
                    entry.setMonday(rs.getString("monday"));
                    entry.setTuesday(rs.getString("tuesday"));
                    entry.setWednesday(rs.getString("wednesday"));
                    entry.setThursday(rs.getString("thursday"));
                    entry.setFriday(rs.getString("friday"));
                    entry.setSaturday(rs.getString("saturday"));
                    entry.setSunday(rs.getString("sunday"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entries;
    }

    public void updateEntry(ScheduleEntry entry) {
        String query = "INSERT INTO schedule (hour, monday, tuesday, wednesday, thursday, friday, saturday, sunday) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                       "ON CONFLICT(hour) DO UPDATE SET " +
                       "monday=excluded.monday, tuesday=excluded.tuesday, wednesday=excluded.wednesday, " +
                       "thursday=excluded.thursday, friday=excluded.friday, saturday=excluded.saturday, " +
                       "sunday=excluded.sunday";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, entry.getHour());
            pstmt.setString(2, entry.getMonday());
            pstmt.setString(3, entry.getTuesday());
            pstmt.setString(4, entry.getWednesday());
            pstmt.setString(5, entry.getThursday());
            pstmt.setString(6, entry.getFriday());
            pstmt.setString(7, entry.getSaturday());
            pstmt.setString(8, entry.getSunday());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
