package com.example.computerscience;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 修复RBAC表字符编码问题的测试类
 */
@SpringBootTest
public class FixRbacEncodingTest {

    // TiDB Cloud 数据库连接配置
    private static final String DB_URL = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/test?useSSL=true&requireSSL=true&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true";
    private static final String USERNAME = "3idqV6EkMzFU5KX.root";
    private static final String PASSWORD = "ypLMSQl9cpyFlTQe";

    @Test
    public void fixRbacEncoding() {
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

            // 读取SQL文件
            String sqlFilePath = "db/migration/fix_rbac_encoding.sql";
            System.out.println("正在读取SQL文件: " + sqlFilePath);
            
            java.io.InputStream inputStream = FixRbacEncodingTest.class.getClassLoader()
                    .getResourceAsStream(sqlFilePath);
            if (inputStream == null) {
                sqlFilePath = "src/main/resources/db/migration/fix_rbac_encoding.sql";
                inputStream = Files.newInputStream(Paths.get(sqlFilePath));
            }
            
            String sqlContent = new String(inputStream.readAllBytes(), "UTF-8");
            inputStream.close();
            System.out.println("✓ SQL文件读取成功\n");

            // 分割SQL语句
            sqlContent = sqlContent.replaceAll("/\\*[\\s\\S]*?\\*/", "");
            String[] statements = sqlContent.split(";");

            statement = connection.createStatement();

            int successCount = 0;
            int errorCount = 0;

            for (String sql : statements) {
                sql = sql.trim();
                if (sql.isEmpty()) {
                    continue;
                }

                // 移除注释
                String[] lines = sql.split("\n");
                StringBuilder cleanedSql = new StringBuilder();
                for (String line : lines) {
                    String trimmedLine = line.trim();
                    if (trimmedLine.isEmpty() || trimmedLine.startsWith("--")) {
                        continue;
                    }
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
                    String preview = sql.length() > 50 ? sql.substring(0, 50) + "..." : sql;
                    System.out.println("执行SQL: " + preview);
                    
                    statement.execute(sql);
                    successCount++;
                    System.out.println("  ✓ 执行成功\n");
                } catch (Exception e) {
                    errorCount++;
                    System.err.println("  ✗ 执行失败: " + e.getMessage());
                    if (errorCount <= 3) {
                        e.printStackTrace();
                    }
                    System.out.println();
                }
            }

            System.out.println("========================================");
            System.out.println("字符编码修复完成！");
            System.out.println("成功: " + successCount + " 条");
            System.out.println("失败: " + errorCount + " 条");
            System.out.println("========================================");

            if (errorCount == 0) {
                System.out.println("\n✓ 字符编码修复成功！请重新查看数据库中的数据。");
            }

        } catch (Exception e) {
            System.err.println("\n✗ 修复字符编码时发生错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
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

