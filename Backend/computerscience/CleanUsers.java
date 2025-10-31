import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Clean User Data Tool
 * Used to delete all user records for testing
 */
public class CleanUsers {
    
    // TiDB Connection Configuration
    private static final String URL = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/computerscience?sslMode=VERIFY_IDENTITY&sslCa=/etc/ssl/certs/ca-certificates.crt";
    private static final String USERNAME = "2PC1Re6RqfJT6Bd.root";
    private static final String PASSWORD = "KTt4k4iPTwXTc7v3";
    
    public static void main(String[] args) {
        System.out.println("Starting to clean user data...");
        
        // SQL statements to delete user data
        String[] sqlStatements = {
            "DELETE FROM study_records WHERE user_id IS NOT NULL",
            "DELETE FROM users"
        };
        
        try (Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            connection.setAutoCommit(false); // Start transaction
            
            for (String sql : sqlStatements) {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    int affectedRows = statement.executeUpdate();
                    System.out.println("Execute SQL: " + sql);
                    System.out.println("Affected rows: " + affectedRows);
                }
            }
            
            connection.commit(); // Commit transaction
            System.out.println("User data cleanup completed!");
            
            // Query remaining user count
            String countSql = "SELECT COUNT(*) FROM users";
            try (PreparedStatement statement = connection.prepareStatement(countSql)) {
                var resultSet = statement.executeQuery();
                if (resultSet.next()) {
                    int count = resultSet.getInt(1);
                    System.out.println("Current total users: " + count);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Database operation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}