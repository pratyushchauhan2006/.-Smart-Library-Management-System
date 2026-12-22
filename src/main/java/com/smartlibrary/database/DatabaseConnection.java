package com.smartlibrary.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages JDBC connections to the SQLite database.
 */
public class DatabaseConnection {
    private static String dbUrl = "jdbc:sqlite:library.db";

    private DatabaseConnection() {
        // Private constructor to prevent instantiation
    }

    public static void setDbUrl(String url) {
        dbUrl = url;
    }

    public static String getDbUrl() {
        return dbUrl;
    }

    /**
     * Opens and returns a new JDBC connection to SQLite with foreign keys enabled.
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }
}
