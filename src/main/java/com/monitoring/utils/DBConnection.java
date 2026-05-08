package com.monitoring.utils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DBConnection {
    private static String URL;
    private static boolean initialized = false;

    static {
        String userHome = System.getProperty("user.home");
        java.io.File appDir = new java.io.File(userHome, ".nt-manage");
        if (!appDir.exists()) {
            appDir.mkdirs();
        }
        URL = "jdbc:sqlite:" + appDir.getAbsolutePath() + "/eisenhower.db";
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection(URL);
            if (!initialized) {
                initDB(conn);
                initialized = true;
            }
            return conn;
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC Driver not found", e);
        }
    }

    private static void initDB(Connection conn) {
        try (InputStream is = DBConnection.class.getResourceAsStream("/sql/init.sql")) {
            if (is != null) {
                String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                try (Statement stmt = conn.createStatement()) {
                    String[] queries = sql.split(";");
                    for (String query : queries) {
                        if (!query.trim().isEmpty()) {
                            stmt.execute(query);
                        }
                    }

                    // Migration: tasks
                    ensureColumnExists(stmt, "tasks", "notifications_enabled", "INTEGER DEFAULT 1");
                    ensureColumnExists(stmt, "tasks", "notification_mode", "TEXT DEFAULT 'AUTO'");
                    ensureColumnExists(stmt, "tasks", "custom_frequency", "INTEGER DEFAULT 60");
                    ensureColumnExists(stmt, "tasks", "objective_id", "INTEGER REFERENCES objectives(id) ON DELETE SET NULL");

                    // Migration: objectives
                    ensureColumnExists(stmt, "objectives", "notifications_enabled", "INTEGER DEFAULT 1");
                    ensureColumnExists(stmt, "objectives", "notification_mode", "TEXT DEFAULT 'AUTO'");
                    ensureColumnExists(stmt, "objectives", "custom_frequency", "INTEGER DEFAULT 60");

                    // Migration: sessions
                    ensureColumnExists(stmt, "sessions", "notifications_enabled", "INTEGER DEFAULT 1");
                    ensureColumnExists(stmt, "sessions", "notification_mode", "TEXT DEFAULT 'AUTO'");
                    ensureColumnExists(stmt, "sessions", "custom_frequency", "INTEGER DEFAULT 60");
                    ensureColumnExists(stmt, "sessions", "due_date", "TEXT");

                    // Migration: notifications
                    ensureColumnExists(stmt, "notifications", "element_deadline", "TEXT");

                    // Create notifications table if it didn't exist in init.sql execution
                    stmt.execute("CREATE TABLE IF NOT EXISTS notifications (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL, element_id INTEGER NOT NULL, date_notification TEXT NOT NULL, element_deadline TEXT, message TEXT, sent INTEGER DEFAULT 0, deleted INTEGER DEFAULT 0)");
                    stmt.execute("CREATE TABLE IF NOT EXISTS realizations (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, description TEXT, date_realization TEXT DEFAULT (datetime('now', 'localtime')))");
                    stmt.execute("CREATE TABLE IF NOT EXISTS rules (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, description TEXT, date_creation TEXT DEFAULT (datetime('now', 'localtime')))");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void ensureColumnExists(Statement stmt, String tableName, String columnName, String columnType) throws SQLException {
        boolean colExists = false;
        try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + tableName + ")")) {
            while (rs.next()) {
                if (columnName.equalsIgnoreCase(rs.getString("name"))) {
                    colExists = true;
                    break;
                }
            }
        }
        if (!colExists) {
            stmt.execute("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnType);
        }
    }

    public static void resetDatabase() {
        try (Connection conn = DriverManager.getConnection(URL)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("DROP TABLE IF EXISTS session_tasks");
                stmt.execute("DROP TABLE IF EXISTS sessions");
                stmt.execute("DROP TABLE IF EXISTS tasks");
                stmt.execute("DROP TABLE IF EXISTS objectives");
                stmt.execute("DROP TABLE IF EXISTS settings");
                stmt.execute("DROP TABLE IF EXISTS schedule");
                initDB(conn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
