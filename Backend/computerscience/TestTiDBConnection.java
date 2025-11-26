import java.sql.*;

public class TestTiDBConnection {
    public static void main(String[] args) {
        System.out.println("Testing TiDB Connection...");

        // TiDB connection parameters from application-tidb.yml
        String url = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/test?sslMode=VERIFY_IDENTITY&enabledTLSProtocols=TLSv1.2,TLSv1.3&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true";
        String username = "3idqV6EkMzFU5KX.root";
        String password = "ypLMSQl9cpyFlTQe";

        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL driver loaded successfully");

            // Establish connection
            Connection conn = DriverManager.getConnection(url, username, password);
            System.out.println("TiDB connection established successfully!");

            // Test query - Count users
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next()) {
                System.out.println("User count in TiDB: " + rs.getInt(1));
            }
            rs.close();

            // Test query - Count feedback
            rs = stmt.executeQuery("SELECT COUNT(*) FROM feedback");
            if (rs.next()) {
                System.out.println("Feedback count in TiDB: " + rs.getInt(1));
            }

            // Check database metadata
            DatabaseMetaData meta = conn.getMetaData();
            System.out.println("Database Product Name: " + meta.getDatabaseProductName());
            System.out.println("Database Product Version: " + meta.getDatabaseProductVersion());
            System.out.println("Driver Name: " + meta.getDriverName());
            System.out.println("Driver Version: " + meta.getDriverVersion());

            // Check existing tables
            System.out.println("\nExisting tables:");
            ResultSet tables = meta.getTables(null, null, "%", new String[] { "TABLE" });
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("- " + tableName);
            }

            rs.close();
            stmt.close();
            conn.close();
            System.out.println("\nTiDB connection test completed successfully!");

        } catch (ClassNotFoundException e) {
            System.err.println("MySQL driver not found: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("SQL Exception: " + e.getMessage());
            e.printStackTrace();

            // Provide troubleshooting suggestions
            System.out.println("\nTroubleshooting suggestions:");
            System.out.println("1. Check if the username and password are correct");
            System.out.println("2. Verify that your IP address is whitelisted in TiDB Cloud");
            System.out.println("3. Check if SSL certificates are properly configured");
            System.out.println("4. Verify network connectivity to TiDB Cloud");
            System.out.println("5. Check TiDB Cloud cluster status");
        }
    }
}