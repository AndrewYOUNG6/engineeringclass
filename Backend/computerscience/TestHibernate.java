import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

public class TestHibernate {
    
    public static void main(String[] args) {
        System.out.println("Testing Hibernate functionality...");
        
        testConnection();
        
        System.out.println("Hibernate test completed!");
    }
    
    private static void testConnection() {
        String url = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/test?useSSL=true&requireSSL=true&serverTimezone=UTC";
        String username = "3idqV6EkMzFU5KX.root";
        String password = "egfXIZN6nKmYn7F3";
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL driver loaded successfully");
            
            Properties props = new Properties();
            props.setProperty("user", username);
            props.setProperty("password", password);
            props.setProperty("useSSL", "true");
            props.setProperty("requireSSL", "true");
            
            Connection conn = DriverManager.getConnection(url, props);
            System.out.println("SUCCESS: TiDB Cloud connection established!");
            
            testHibernateTables(conn);
            
            conn.close();
            System.out.println("Connection closed successfully");
            
        } catch (Exception e) {
            System.err.println("Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void testHibernateTables(Connection conn) {
        try {
            Statement stmt = conn.createStatement();
            
            String[] tables = {"users", "questions", "study_records"};
            
            for (String table : tables) {
                try {
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM " + table);
                    if (rs.next()) {
                        int count = rs.getInt("count");
                        System.out.println("Table '" + table + "' contains " + count + " records");
                    }
                    rs.close();
                } catch (Exception e) {
                    System.out.println("Table '" + table + "' not found or error: " + e.getMessage());
                }
            }
            
            System.out.println("\nUsers table details:");
            ResultSet rs = stmt.executeQuery("SELECT id, username, email, name, role, status, created_at FROM users LIMIT 5");
            while (rs.next()) {
                System.out.println("ID: " + rs.getLong("id") + 
                                 ", Username: " + rs.getString("username") + 
                                 ", Email: " + rs.getString("email") + 
                                 ", Name: " + rs.getString("name") + 
                                 ", Role: " + rs.getString("role") + 
                                 ", Status: " + rs.getString("status") + 
                                 ", Created: " + rs.getTimestamp("created_at"));
            }
            rs.close();
            
            stmt.close();
            
        } catch (Exception e) {
            System.err.println("Table test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}