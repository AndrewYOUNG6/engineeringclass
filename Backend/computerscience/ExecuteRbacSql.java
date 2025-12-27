import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

/**
 * 执行RBAC表创建SQL脚本
 */
public class ExecuteRbacSql {
    
    // TiDB Cloud 数据库连接配置
    private static final String DB_URL = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/test?useSSL=true&requireSSL=true&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true";
    private static final String USERNAME = "3idqV6EkMzFU5KX.root";
    private static final String PASSWORD = "ypLMSQl9cpyFlTQe";
    
    public static void main(String[] args) {
        Connection connection = null;
        Statement statement = null;
        
        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 建立连接
            System.out.println("正在连接到TiDB数据库...");
            connection = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
            System.out.println("数据库连接成功！");
            
            // 读取SQL文件
            String sqlFilePath = "src/main/resources/db/migration/create_rbac_tables.sql";
            System.out.println("正在读取SQL文件: " + sqlFilePath);
            String sqlContent = new String(Files.readAllBytes(Paths.get(sqlFilePath)));
            
            // 分割SQL语句（按分号和换行符分割）
            // 移除注释和空行
            String[] statements = sqlContent.split(";");
            
            statement = connection.createStatement();
            
            int successCount = 0;
            int errorCount = 0;
            
            for (String sql : statements) {
                // 清理SQL语句
                sql = sql.trim();
                
                // 跳过空语句和注释
                if (sql.isEmpty() || sql.startsWith("--") || sql.startsWith("/*")) {
                    continue;
                }
                
                // 移除单行注释
                sql = sql.replaceAll("--.*", "");
                sql = sql.replaceAll("//.*", "");
                
                // 移除多行注释
                sql = sql.replaceAll("/\\*.*?\\*/", "");
                
                sql = sql.trim();
                
                if (sql.isEmpty()) {
                    continue;
                }
                
                try {
                    System.out.println("\n执行SQL: " + sql.substring(0, Math.min(100, sql.length())) + "...");
                    statement.execute(sql);
                    successCount++;
                    System.out.println("✓ 执行成功");
                } catch (Exception e) {
                    errorCount++;
                    System.err.println("✗ 执行失败: " + e.getMessage());
                    // 如果是表已存在的错误，可以忽略
                    if (e.getMessage().contains("already exists") || 
                        e.getMessage().contains("Duplicate")) {
                        System.out.println("  (表或数据已存在，跳过)");
                        errorCount--; // 不算错误
                    } else {
                        e.printStackTrace();
                    }
                }
            }
            
            System.out.println("\n========================================");
            System.out.println("SQL脚本执行完成！");
            System.out.println("成功: " + successCount + " 条");
            System.out.println("失败: " + errorCount + " 条");
            System.out.println("========================================");
            
        } catch (Exception e) {
            System.err.println("执行SQL脚本时发生错误: " + e.getMessage());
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

