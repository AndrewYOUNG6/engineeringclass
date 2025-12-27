package com.example.computerscience;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 执行RBAC表创建SQL脚本的测试类
 */
@SpringBootTest
public class ExecuteRbacSqlTest {

    // TiDB Cloud 数据库连接配置
    private static final String DB_URL = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/test?useSSL=true&requireSSL=true&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true";
    private static final String USERNAME = "3idqV6EkMzFU5KX.root";
    private static final String PASSWORD = "ypLMSQl9cpyFlTQe";

    @Test
    public void executeRbacSql() {
        Connection connection = null;
        Statement statement = null;

        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");

            // 建立连接
            System.out.println("正在连接到TiDB数据库...");
            connection = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
            // 设置连接字符集为utf8mb4
            try (Statement setCharset = connection.createStatement()) {
                setCharset.execute("SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci");
            }
            System.out.println("✓ 数据库连接成功！\n");

            // 读取SQL文件 - 使用类路径资源
            String sqlFilePath = "db/migration/create_rbac_tables.sql";
            System.out.println("正在读取SQL文件: " + sqlFilePath);
            
            // 尝试从类路径读取
            java.io.InputStream inputStream = ExecuteRbacSqlTest.class.getClassLoader()
                    .getResourceAsStream(sqlFilePath);
            if (inputStream == null) {
                // 如果类路径找不到，尝试从文件系统读取
                sqlFilePath = "src/main/resources/db/migration/create_rbac_tables.sql";
                inputStream = Files.newInputStream(Paths.get(sqlFilePath));
            }
            
            String sqlContent = new String(inputStream.readAllBytes());
            inputStream.close();
            System.out.println("✓ SQL文件读取成功\n");

            // 分割SQL语句（按分号分割，但保留多行语句）
            // 先移除注释块
            sqlContent = sqlContent.replaceAll("/\\*[\\s\\S]*?\\*/", "");
            
            // 按分号分割
            String[] statements = sqlContent.split(";");

            statement = connection.createStatement();

            int successCount = 0;
            int skipCount = 0;
            int errorCount = 0;

            for (String sql : statements) {
                // 清理SQL语句
                sql = sql.trim();

                // 跳过空语句
                if (sql.isEmpty()) {
                    continue;
                }

                // 移除单行注释和行尾注释
                String[] lines = sql.split("\n");
                StringBuilder cleanedSql = new StringBuilder();
                for (String line : lines) {
                    String trimmedLine = line.trim();
                    // 跳过空行和纯注释行
                    if (trimmedLine.isEmpty() || trimmedLine.startsWith("--")) {
                        continue;
                    }
                    // 移除行尾注释
                    int commentIndex = trimmedLine.indexOf("--");
                    if (commentIndex >= 0) {
                        trimmedLine = trimmedLine.substring(0, commentIndex).trim();
                    }
                    if (!trimmedLine.isEmpty()) {
                        cleanedSql.append(trimmedLine).append(" ");
                    }
                }
                sql = cleanedSql.toString().trim();

                if (sql.isEmpty()) {
                    continue;
                }

                try {
                    // 显示SQL的前50个字符
                    String preview = sql.length() > 50 ? sql.substring(0, 50) + "..." : sql;
                    System.out.println("执行SQL: " + preview);
                    
                    statement.execute(sql);
                    successCount++;
                    System.out.println("  ✓ 执行成功\n");
                } catch (Exception e) {
                    String errorMsg = e.getMessage();
                    // 如果是表已存在或数据重复的错误，可以忽略
                    if (errorMsg != null && (
                        errorMsg.contains("already exists") ||
                        errorMsg.contains("Duplicate") ||
                        errorMsg.contains("duplicate entry"))) {
                        skipCount++;
                        System.out.println("  ⊙ 已存在，跳过\n");
                    } else {
                        errorCount++;
                        System.err.println("  ✗ 执行失败: " + errorMsg);
                        // 只打印关键错误，不打印完整堆栈
                        if (errorCount <= 3) {
                            e.printStackTrace();
                        }
                        System.out.println();
                    }
                }
            }

            System.out.println("========================================");
            System.out.println("SQL脚本执行完成！");
            System.out.println("成功: " + successCount + " 条");
            System.out.println("跳过: " + skipCount + " 条（已存在）");
            System.out.println("失败: " + errorCount + " 条");
            System.out.println("========================================");

            if (errorCount == 0) {
                System.out.println("\n✓ 所有SQL语句执行成功！RBAC表已创建并初始化完成。");
            }

        } catch (Exception e) {
            System.err.println("\n✗ 执行SQL脚本时发生错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 关闭资源
            try {
                if (statement != null) {
                    statement.close();
                }
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                    System.out.println("\n数据库连接已关闭");
                }
            } catch (Exception e) {
                System.err.println("关闭连接时发生错误: " + e.getMessage());
            }
        }
    }
}

