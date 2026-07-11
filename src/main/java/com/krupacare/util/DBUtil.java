package com.krupacare.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Simple JDBC connection helper.
 *
 * If you're running this in Eclipse/Tomcat by hand, just edit the three
 * DEFAULT_* constants below to match your MySQL setup - nothing else to do.
 *
 * If you're running this via the provided docker-compose.yml, it instead
 * reads DB_URL / DB_USER / DB_PASS from environment variables that
 * docker-compose sets automatically, so you don't need to touch this file.
 */
public class DBUtil {

    private static final String DEFAULT_DB_URL  = "jdbc:mysql://localhost:3306/krupacare?useSSL=false&serverTimezone=UTC";
    private static final String DEFAULT_DB_USER = "root";
    private static final String DEFAULT_DB_PASS = "root";

    private static final String DB_URL  = envOrDefault("DB_URL", DEFAULT_DB_URL);
    private static final String DB_USER = envOrDefault("DB_USER", DEFAULT_DB_USER);
    private static final String DB_PASS = envOrDefault("DB_PASS", DEFAULT_DB_PASS);

    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}
