package com.example.computerscience;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TestDBConnection {
    
    // Database connection configuration - consistent with application-tidb.yml
    private static final String DB_URL = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/test";
    private static final String USERNAME = "3idqV6EkMzFU5KX.root";
    private static final String PASSWORD = "egfXIZN6nKmYn7F3";
    
    public static void main(String[] args) {
        System.out.println("Starting TiDB database connection test...");
        
        Connection connection = null;
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            connection = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
            
            if (connection != null && !connection.isClosed()) {
                System.out.println("SUCCESS: Connected to TiDB database!");
                
                // Test query
                testDatabaseQuery(connection);
                
                // Test insert
                testDatabaseInsert(connection);
                
                connection.close();
                System.out.println("SUCCESS: Database connection test completed!");
            } else {
                System.out.println("ERROR: Unable to establish database connection");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("ERROR: MySQL driver not found: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("ERROR: Database connection error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (connection != null) {
                try {
                    if (!connection.isClosed()) {
                        connection.close();
                    }
                } catch (SQLException e) {
                    System.err.println("ERROR: Failed to close connection: " + e.getMessage());
                }
            }
        }
    }
    
    private static void testDatabaseQuery(Connection connection) {
        try {
            PreparedStatement stmt = connection.prepareStatement("SELECT 1 as test");
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int result = rs.getInt("test");
                System.out.println("SUCCESS: Database query test passed, return value: " + result);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("ERROR: Database query test failed: " + e.getMessage());
        }
    }
    
    private static void testDatabaseInsert(Connection connection) {
        try {
            // First delete test data (if exists)
            PreparedStatement deleteStmt = connection.prepareStatement("DELETE FROM users WHERE email = ?");
            deleteStmt.setString(1, "test@example.com");
            deleteStmt.executeUpdate();
            deleteStmt.close();
            
            // Insert test data
            PreparedStatement insertStmt = connection.prepareStatement(
                "INSERT INTO users (username, email, password, name, role, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())");
            insertStmt.setString(1, "testuser");
            insertStmt.setString(2, "test@example.com");
            insertStmt.setString(3, "hashed_password");
            insertStmt.setString(4, "Test User");
            insertStmt.setString(5, "STUDENT");
            insertStmt.setString(6, "ACTIVE");
            
            int rowsAffected = insertStmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("SUCCESS: Database insert test passed, rows affected: " + rowsAffected);
            }
            
            insertStmt.close();
            
            // Clean up test data
            PreparedStatement cleanupStmt = connection.prepareStatement("DELETE FROM users WHERE email = ?");
            cleanupStmt.setString(1, "test@example.com");
            cleanupStmt.executeUpdate();
            cleanupStmt.close();
            
        } catch (SQLException e) {
            System.err.println("ERROR: Database insert test failed: " + e.getMessage());
        }
    }
}