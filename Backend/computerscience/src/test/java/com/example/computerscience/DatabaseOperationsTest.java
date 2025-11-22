package com.example.computerscience;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class DatabaseOperationsTest {

    // Database connection configuration - consistent with application-tidb-prod.yml
    private static final String DB_URL = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/test?useSSL=true&requireSSL=true&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true";
    private static final String USERNAME = "3idqV6EkMzFU5KX.root";
    private static final String PASSWORD = "ypLMSQl9cpyFlTQe";

    @Test
    public void testDatabaseOperations() {
        Connection connection = null;
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish connection
            connection = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);

            assertNotNull(connection, "Connection should not be null");
            assertFalse(connection.isClosed(), "Connection should be open");

            // Test 1: Simple query
            testSimpleQuery(connection);
            
            // Test 2: Insert operation
            testInsertOperation(connection);
            
            // Test 3: Query inserted data
            testQueryInsertedData(connection);
            
            // Test 4: Update operation
            testUpdateOperation(connection);
            
            // Test 5: Delete operation
            testDeleteOperation(connection);

            System.out.println("SUCCESS: All database operations tests passed!");

        } catch (ClassNotFoundException e) {
            fail("MySQL driver not found: " + e.getMessage());
        } catch (SQLException e) {
            fail("Database operation error: " + e.getMessage());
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
    
    private void testSimpleQuery(Connection connection) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT 1 as test");
        ResultSet rs = stmt.executeQuery();
        assertTrue(rs.next(), "Result set should have at least one row");
        assertEquals(1, rs.getInt("test"), "Query should return 1");
        rs.close();
        stmt.close();
        System.out.println("SUCCESS: Simple query test passed!");
    }
    
    private void testInsertOperation(Connection connection) throws SQLException {
        // Clean up any existing test data
        PreparedStatement deleteStmt = connection.prepareStatement("DELETE FROM users WHERE email = ?");
        deleteStmt.setString(1, "integration_test@example.com");
        deleteStmt.executeUpdate();
        deleteStmt.close();
        
        // Insert test data
        PreparedStatement insertStmt = connection.prepareStatement(
            "INSERT INTO users (username, email, password, name, role, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())",
            Statement.RETURN_GENERATED_KEYS);
        insertStmt.setString(1, "integration_test_user");
        insertStmt.setString(2, "integration_test@example.com");
        insertStmt.setString(3, "hashed_password");
        insertStmt.setString(4, "Integration Test User");
        insertStmt.setString(5, "STUDENT");
        insertStmt.setString(6, "ACTIVE");
        
        int rowsAffected = insertStmt.executeUpdate();
        assertEquals(1, rowsAffected, "Should insert exactly one row");
        
        // Get generated ID
        ResultSet generatedKeys = insertStmt.getGeneratedKeys();
        assertTrue(generatedKeys.next(), "Should have generated keys");
        long userId = generatedKeys.getLong(1);
        assertTrue(userId > 0, "Generated user ID should be positive");
        generatedKeys.close();
        insertStmt.close();
        
        System.out.println("SUCCESS: Insert operation test passed! User ID: " + userId);
    }
    
    private void testQueryInsertedData(Connection connection) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT id, username, email, name, role, status FROM users WHERE email = ?");
        stmt.setString(1, "integration_test@example.com");
        ResultSet rs = stmt.executeQuery();
        
        assertTrue(rs.next(), "Should find the inserted user");
        assertEquals("integration_test_user", rs.getString("username"));
        assertEquals("integration_test@example.com", rs.getString("email"));
        assertEquals("Integration Test User", rs.getString("name"));
        assertEquals("STUDENT", rs.getString("role"));
        assertEquals("ACTIVE", rs.getString("status"));
        
        rs.close();
        stmt.close();
        System.out.println("SUCCESS: Query inserted data test passed!");
    }
    
    private void testUpdateOperation(Connection connection) throws SQLException {
        PreparedStatement updateStmt = connection.prepareStatement(
            "UPDATE users SET name = ?, updated_at = NOW() WHERE email = ?");
        updateStmt.setString(1, "Updated Integration Test User");
        updateStmt.setString(2, "integration_test@example.com");
        
        int rowsAffected = updateStmt.executeUpdate();
        assertEquals(1, rowsAffected, "Should update exactly one row");
        updateStmt.close();
        
        // Verify update
        PreparedStatement verifyStmt = connection.prepareStatement(
            "SELECT name FROM users WHERE email = ?");
        verifyStmt.setString(1, "integration_test@example.com");
        ResultSet rs = verifyStmt.executeQuery();
        
        assertTrue(rs.next(), "Should find the updated user");
        assertEquals("Updated Integration Test User", rs.getString("name"));
        
        rs.close();
        verifyStmt.close();
        System.out.println("SUCCESS: Update operation test passed!");
    }
    
    private void testDeleteOperation(Connection connection) throws SQLException {
        PreparedStatement deleteStmt = connection.prepareStatement("DELETE FROM users WHERE email = ?");
        deleteStmt.setString(1, "integration_test@example.com");
        
        int rowsAffected = deleteStmt.executeUpdate();
        assertEquals(1, rowsAffected, "Should delete exactly one row");
        deleteStmt.close();
        
        // Verify deletion
        PreparedStatement verifyStmt = connection.prepareStatement(
            "SELECT COUNT(*) as count FROM users WHERE email = ?");
        verifyStmt.setString(1, "integration_test@example.com");
        ResultSet rs = verifyStmt.executeQuery();
        
        assertTrue(rs.next(), "Should get count result");
        assertEquals(0, rs.getInt("count"), "Should have zero rows after deletion");
        
        rs.close();
        verifyStmt.close();
        System.out.println("SUCCESS: Delete operation test passed!");
    }
}