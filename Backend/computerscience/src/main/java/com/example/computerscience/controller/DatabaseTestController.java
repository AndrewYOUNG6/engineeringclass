package com.example.computerscience.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据库连接测试控制器
 * 用于测试TiDB Cloud MySQL连接
 * 
 * 临时禁用 - 等待数据库配置完成
 */
//@RestController
//@RequestMapping("/api/db")
public class DatabaseTestController {

    @Autowired
    private DataSource dataSource;

    @Value("${spring.datasource.url}")
    private String databaseUrl;

    @Value("${spring.datasource.username}")
    private String databaseUsername;

    /**
     * 测试数据库连接
     */
    @GetMapping("/test")
    public Map<String, Object> testDatabaseConnection() {
        Map<String, Object> result = new HashMap<>();
        
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            
            result.put("success", true);
            result.put("message", "数据库连接成功");
            result.put("databaseProductName", metaData.getDatabaseProductName());
            result.put("databaseProductVersion", metaData.getDatabaseProductVersion());
            result.put("driverName", metaData.getDriverName());
            result.put("driverVersion", metaData.getDriverVersion());
            result.put("connectionUrl", metaData.getURL());
            result.put("username", metaData.getUserName());
            
            // 测试查询
            try (java.sql.Statement statement = connection.createStatement();
                 java.sql.ResultSet resultSet = statement.executeQuery("SELECT 1")) {
                if (resultSet.next()) {
                    result.put("testQuery", "SELECT 1 执行成功");
                    result.put("testResult", resultSet.getInt(1));
                }
            }
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
            result.put("databaseUrl", databaseUrl);
            result.put("databaseUsername", databaseUsername);
        }
        
        return result;
    }

    /**
     * 获取数据库配置信息
     */
    @GetMapping("/config")
    public Map<String, Object> getDatabaseConfig() {
        Map<String, Object> result = new HashMap<>();
        
        result.put("databaseUrl", databaseUrl);
        result.put("databaseUsername", databaseUsername);
        result.put("driverClassName", "com.mysql.cj.jdbc.Driver");
        result.put("connectionTimeout", "20000ms");
        result.put("idleTimeout", "300000ms");
        result.put("maxLifetime", "1200000ms");
        result.put("maximumPoolSize", "10");
        result.put("minimumIdle", "5");
        
        return result;
    }

    /**
     * 获取数据库状态信息
     */
    @GetMapping("/status")
    public Map<String, Object> getDatabaseStatus() {
        Map<String, Object> result = new HashMap<>();
        
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            
            result.put("connected", true);
            result.put("autoCommit", connection.getAutoCommit());
            result.put("readOnly", connection.isReadOnly());
            result.put("transactionIsolation", getTransactionIsolationLevel(connection.getTransactionIsolation()));
            
            // 获取数据库基本信息
            result.put("databaseProductName", metaData.getDatabaseProductName());
            result.put("databaseProductVersion", metaData.getDatabaseProductVersion());
            
            // 获取连接池信息（如果可用）
            try {
                com.zaxxer.hikari.HikariDataSource poolDataSource = (com.zaxxer.hikari.HikariDataSource) dataSource;
                result.put("poolSize", poolDataSource.getHikariPoolMXBean().getTotalConnections());
                result.put("activeConnections", poolDataSource.getHikariPoolMXBean().getActiveConnections());
                result.put("idleConnections", poolDataSource.getHikariPoolMXBean().getIdleConnections());
                result.put("waitingForConnection", poolDataSource.getHikariPoolMXBean().getThreadsAwaitingConnection());
            } catch (Exception e) {
                result.put("poolInfo", "无法获取连接池信息: " + e.getMessage());
            }
            
        } catch (Exception e) {
            result.put("connected", false);
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
        }
        
        return result;
    }

    /**
     * 执行简单查询测试
     */
    @GetMapping("/query-test")
    public Map<String, Object> testQuery() {
        Map<String, Object> result = new HashMap<>();
        
        try (Connection connection = dataSource.getConnection()) {
            // 执行多个测试查询
            try (java.sql.Statement statement = connection.createStatement()) {
                
                // 测试1：简单查询
                try (java.sql.ResultSet rs1 = statement.executeQuery("SELECT 1 as test_value, 'Hello TiDB' as test_message")) {
                    if (rs1.next()) {
                        result.put("test1_value", rs1.getInt("test_value"));
                        result.put("test1_message", rs1.getString("test_message"));
                    }
                }
                
                // 测试2：获取当前时间
                try (java.sql.ResultSet rs2 = statement.executeQuery("SELECT NOW() as current_time")) {
                    if (rs2.next()) {
                        result.put("current_time", rs2.getTimestamp("current_time").toString());
                    }
                }
                
                // 测试3：获取数据库版本
                try (java.sql.ResultSet rs3 = statement.executeQuery("SELECT VERSION() as version")) {
                    if (rs3.next()) {
                        result.put("database_version", rs3.getString("version"));
                    }
                }
                
                result.put("success", true);
                result.put("message", "所有查询测试通过");
            }
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
        }
        
        return result;
    }

    private String getTransactionIsolationLevel(int level) {
        switch (level) {
            case 1: return "READ_UNCOMMITTED";
            case 2: return "READ_COMMITTED";
            case 4: return "REPEATABLE_READ";
            case 8: return "SERIALIZABLE";
            default: return "UNKNOWN(" + level + ")";
        }
    }
}