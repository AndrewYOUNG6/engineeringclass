package com.example.computerscience;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 添加 role_code 字段到 users 表的测试类
 */
@SpringBootTest
public class AddRoleCodeToUsersTest {

    // TiDB Cloud 数据库连接配置
    private static final String DB_URL = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/test?useSSL=true&requireSSL=true&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true";
    private static final String USERNAME = "3idqV6EkMzFU5KX.root";
    private static final String PASSWORD = "ypLMSQl9cpyFlTQe";

    @Test
    public void addRoleCodeToUsers() {
        Connection connection = null;
        Statement statement = null;

        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");

            // 建立连接
            System.out.println("正在连接到TiDB数据库...");
            connection = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
            System.out.println("✓ 数据库连接成功！\n");

            // 设置会话字符集为utf8mb4
            try (Statement setNamesStmt = connection.createStatement()) {
                setNamesStmt.execute("SET NAMES utf8mb4;");
                System.out.println("✓ 已设置数据库会话字符集为 utf8mb4\n");
            }

            // 读取SQL文件
            String sqlFilePath = "db/migration/add_role_code_to_users.sql";
            System.out.println("正在读取SQL文件: " + sqlFilePath);

            // 尝试从类路径读取
            java.io.InputStream inputStream = AddRoleCodeToUsersTest.class.getClassLoader()
                    .getResourceAsStream(sqlFilePath);
            if (inputStream == null) {
                // 如果类路径找不到，尝试从文件系统读取
                sqlFilePath = "Backend/computerscience/src/main/resources/db/migration/add_role_code_to_users.sql";
                inputStream = Files.newInputStream(Paths.get(sqlFilePath));
            }

            String sqlContent = new String(inputStream.readAllBytes());
            inputStream.close();
            System.out.println("✓ SQL文件读取成功\n");

            // 分割SQL语句（按分号分割）
            sqlContent = sqlContent.replaceAll("/\\*[\\s\\S]*?\\*/", "");

            List<String> statements = Arrays.stream(sqlContent.split(";"))
                    .map(s -> {
                        String cleaned = s.trim();
                        String[] lines = cleaned.split("\n");
                        StringBuilder sb = new StringBuilder();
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
                                sb.append(trimmedLine).append(" ");
                            }
                        }
                        return sb.toString().trim();
                    })
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());

            statement = connection.createStatement();

            int successCount = 0;
            int skipCount = 0;
            int errorCount = 0;

            for (String sql : statements) {
                try {
                    String preview = sql.length() > 50 ? sql.substring(0, 50) + "..." : sql;
                    System.out.println("执行SQL: " + preview);

                    statement.execute(sql);
                    successCount++;
                    System.out.println("  ✓ 执行成功\n");
                } catch (Exception e) {
                    String errorMsg = e.getMessage();
                    // 如果是字段已存在的错误，可以忽略
                    if (errorMsg != null && (
                        errorMsg.contains("Duplicate column name") ||
                        errorMsg.contains("already exists") ||
                        errorMsg.contains("Duplicate"))) {
                        skipCount++;
                        System.out.println("  ⊙ 字段已存在，跳过\n");
                    } else {
                        errorCount++;
                        System.err.println("  ✗ 执行失败: " + errorMsg);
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
                System.out.println("\n✓ 所有SQL语句执行成功！role_code 字段已添加到 users 表。");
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

