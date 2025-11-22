package com.example.computerscience;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class DatabaseConnectionTest {

    // Database connection configuration - consistent with application-tidb-prod.yml
    private static final String DB_URL = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/test?useSSL=true&requireSSL=true&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true";
    private static final String USERNAME = "3idqV6EkMzFU5KX.root";
    private static final String PASSWORD = "ypLMSQl9cpyFlTQe";

    @Test
    public void testDatabaseConnection() {
        Connection connection = null;
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish connection
            connection = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);

            assertNotNull(connection, "Connection should not be null");
            assertFalse(connection.isClosed(), "Connection should be open");

            // Test query
            PreparedStatement stmt = connection.prepareStatement("SELECT 1 as test");
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next(), "Result set should have at least one row");
            assertEquals(1, rs.getInt("test"), "Query should return 1");

            rs.close();
            stmt.close();

            System.out.println("SUCCESS: Database connection test passed!");

        } catch (ClassNotFoundException e) {
            fail("MySQL driver not found: " + e.getMessage());
        } catch (SQLException e) {
            fail("Database connection error: " + e.getMessage());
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
}