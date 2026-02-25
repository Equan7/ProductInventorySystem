package com.inventory.util;

import java.sql.*;
import java.util.ResourceBundle;

public class DBConnection {
    private static DBConnection instance;
    private Connection connection;

    private DBConnection() {
        // Private constructor - use getInstance()
    }

    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            // Always create a new connection when needed
            ResourceBundle bundle = ResourceBundle.getBundle("database");
            String url = bundle.getString("db.url");
            String user = bundle.getString("db.user");
            String password = bundle.getString("db.password");
            String driver = bundle.getString("db.driver");

            Class.forName(driver);
            this.connection = DriverManager.getConnection(url, user, password);
            System.out.println("Database connected successfully!");
            return this.connection;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    public static void close(ResultSet rs, PreparedStatement ps) {
        try { if (rs != null) rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void close(PreparedStatement ps) {
        close(null, ps);
    }
}