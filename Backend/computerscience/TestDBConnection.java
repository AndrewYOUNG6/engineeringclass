import java.sql.*;
import java.util.Properties;

public class TestDBConnection {
    public static void main(String[] args) {
        // Get connection info from environment variables or application-tidb.yml
        String host = System.getenv("TIDB_HOST");
        String port = System.getenv("TIDB_PORT");
        String database = System.getenv("TIDB_DATABASE");
        String username = System.getenv("TIDB_USERNAME");
        String password = System.getenv("TIDB_PASSWORD");
        
        // Use defaults if environment variables not set
        if (host == null) host = "gateway01.ap-southeast-1.prod.aws.tidbcloud.com";
        if (port == null) port = "4000";
        if (database == null) database = "test";
        if (username == null) username = "3idqV6EkMzFU5KX.root";
        if (password == null) password = "86w2tez8Xs0wQt47";
        
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database + 
                    "?useSSL=true&requireSSL=true&serverTimezone=UTC";
        
        System.out.println("Testing TiDB Cloud connection...");
        System.out.println("Host: " + host);
        System.out.println("Port: " + port);
        System.out.println("Database: " + database);
        System.out.println("Username: " + username);
        System.out.println("URL: " + url);
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL driver loaded successfully");
            
            // Test connection
            Connection conn = DriverManager.getConnection(url, username, password);
            System.out.println("SUCCESS: TiDB Cloud connection established!");
            
            // List all tables in database
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(database, null, "%", new String[]{"TABLE"});
            
            System.out.println("\nTables in database:");
            boolean hasTables = false;
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("- " + tableName);
                hasTables = true;
            }
            
            if (!hasTables) {
                System.out.println("WARNING: No tables found in database!");
            }
            
            // Check if users table exists
            ResultSet usersTable = meta.getTables(database, null, "users", new String[]{"TABLE"});
            if (usersTable.next()) {
                System.out.println("SUCCESS: users table exists");
                
                // Show users table structure
                ResultSet columns = meta.getColumns(database, null, "users", "%");
                System.out.println("\nusers table structure:");
                while (columns.next()) {
                    String columnName = columns.getString("COLUMN_NAME");
                    String columnType = columns.getString("TYPE_NAME");
                    int columnSize = columns.getInt("COLUMN_SIZE");
                    System.out.println("  " + columnName + " " + columnType + "(" + columnSize + ")");
                }
                
                // Count records in users table
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
                if (rs.next()) {
                    int count = rs.getInt("count");
                    System.out.println("\nUsers table contains " + count + " records");
                }
                stmt.close();
                
            } else {
                System.out.println("ERROR: users table does not exist!");
            }
            
            // Try to create a simple table to test DDL operations
            try {
                Statement stmt = conn.createStatement();
                String createTableSQL = "CREATE TABLE IF NOT EXISTS test_table (" +
                                       "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                                       "name VARCHAR(100)," +
                                       "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                                       ")";
                stmt.executeUpdate(createTableSQL);
                System.out.println("SUCCESS: Created test_table successfully!");
                
                // Insert a test record
                String insertSQL = "INSERT INTO test_table (name) VALUES ('Test Record')";
                stmt.executeUpdate(insertSQL);
                System.out.println("SUCCESS: Inserted test record!");
                
                // Query the test record
                ResultSet rs = stmt.executeQuery("SELECT * FROM test_table");
                System.out.println("Test table contents:");
                while (rs.next()) {
                    System.out.println("ID: " + rs.getLong("id") + ", Name: " + rs.getString("name") + ", Created: " + rs.getTimestamp("created_at"));
                }
                
                // Clean up
                stmt.executeUpdate("DROP TABLE test_table");
                System.out.println("SUCCESS: Cleaned up test table!");
                
                stmt.close();
            } catch (Exception e) {
                System.out.println("WARNING: DDL operations failed: " + e.getMessage());
            }
            
            conn.close();
            
        } catch (Exception e) {
            System.err.println("ERROR: TiDB Cloud connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}