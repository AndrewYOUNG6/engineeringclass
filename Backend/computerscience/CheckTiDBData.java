import java.sql.*;

public class CheckTiDBData {
    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/test?useSSL=true&requireSSL=true&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true";
            String username = "3idqV6EkMzFU5KX.root";
            String password = "ypLMSQl9cpyFlTQe";
            
            System.out.println("Attempting connection with production password...");
            Connection conn = DriverManager.getConnection(url, username, password);
            System.out.println("Connection successful!");
            
            Statement stmt = conn.createStatement();
            
            // Check users table
            try {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
                if (rs.next()) {
                    System.out.println("Users count: " + rs.getLong("count"));
                }
                rs.close();
            } catch (Exception e) {
                System.out.println("Error querying users table: " + e.getMessage());
            }
            
            // Check if table exists
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, "users", null);
            if (tables.next()) {
                System.out.println("Users table exists");
            } else {
                System.out.println("Users table does not exist");
            }
            tables.close();
            
            stmt.close();
            conn.close();
            
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}