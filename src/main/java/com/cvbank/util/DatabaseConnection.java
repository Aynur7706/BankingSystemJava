package com.cvbank.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String URL = getenvOrDefault("BANK_DB_URL", "jdbc:mysql://localhost:3306/banking_system_java");
    private static final String USER = getenvOrDefault("BANK_DB_USER", "root");
    private static final String PASSWORD = getenvOrDefault("BANK_DB_PASSWORD", "");

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String getenvOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
