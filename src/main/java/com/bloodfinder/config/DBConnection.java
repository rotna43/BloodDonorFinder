package com.bloodfinder.config;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DBConnection {
    private static Connection connection = null;
    private static String dbType = "UNKNOWN";

    public static Connection getConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    return connection;
                }
            } catch (SQLException e) {
                // Connection is closed, will reconnect
            }
        }

        // Try MySQL first
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Auto create database if it doesn't exist
            String mysqlUrl = "jdbc:mysql://localhost:3306/blood_donor_finder?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false";
            String mysqlUser = "root";
            String mysqlPassword = "root"; 
            
            connection = DriverManager.getConnection(mysqlUrl, mysqlUser, mysqlPassword);
            dbType = "MYSQL";
            System.out.println("Successfully connected to MySQL database: blood_donor_finder");
        } catch (Exception mysqlEx) {
            System.err.println("MySQL connection failed: " + mysqlEx.getMessage());
            System.out.println("Falling back to local SQLite database...");
            
            // Try SQLite
            try {
                Class.forName("org.sqlite.JDBC");
                String sqliteUrl = "jdbc:sqlite:blood_donor_finder.db";
                connection = DriverManager.getConnection(sqliteUrl);
                dbType = "SQLITE";
                
                // Enable Foreign Key support in SQLite
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("PRAGMA foreign_keys = ON;");
                }
                
                System.out.println("Successfully connected to SQLite database: blood_donor_finder.db");
            } catch (Exception sqliteEx) {
                System.err.println("SQLite connection also failed: " + sqliteEx.getMessage());
                throw new RuntimeException("Fatal: Database connection could not be established.", sqliteEx);
            }
        }

        // Initialize schema tables & seed data
        initializeSchema();

        return connection;
    }

    public static String getDbType() {
        return dbType;
    }

    private static void initializeSchema() {
        try {
            InputStream is = DBConnection.class.getResourceAsStream("/sql/schema.sql");
            if (is == null) {
                System.err.println("Warning: schema.sql not found in resources!");
                return;
            }

            String schemaSql;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                schemaSql = reader.lines().collect(Collectors.joining("\n"));
            }

            // SQLite compatibility modifications
            if ("SQLITE".equals(dbType)) {
                schemaSql = schemaSql.replace("AUTO_INCREMENT", "");
            }

            // Split into separate statements by semicolon
            // Simple split but strip empty/comments
            String[] statements = schemaSql.split(";");
            try (Statement stmt = connection.createStatement()) {
                for (String sql : statements) {
                    String cleanSql = sql.trim();
                    if (cleanSql.isEmpty()) {
                        continue;
                    }
                    
                    // Filter out comment lines before sending to DB
                    StringBuilder execSql = new StringBuilder();
                    for (String line : cleanSql.split("\n")) {
                        String cleanLine = line.trim();
                        if (!cleanLine.startsWith("--") && !cleanLine.isEmpty()) {
                            execSql.append(line).append("\n");
                        }
                    }
                    
                    String sqlToRun = execSql.toString().trim();
                    if (sqlToRun.isEmpty()) {
                        continue;
                    }

                    try {
                        stmt.execute(sqlToRun);
                    } catch (SQLException ex) {
                        System.err.println("Error executing SQL statement: " + sqlToRun);
                        System.err.println("Details: " + ex.getMessage());
                    }
                }
            }
            System.out.println("Database schema initialized successfully.");
        } catch (Exception e) {
            System.err.println("Error reading or executing schema.sql: " + e.getMessage());
        }
    }
}
