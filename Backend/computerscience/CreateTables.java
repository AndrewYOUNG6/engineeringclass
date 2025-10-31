import java.sql.*;

public class CreateTables {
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
        
        System.out.println("Creating tables in TiDB Cloud...");
        System.out.println("Host: " + host);
        System.out.println("Database: " + database);
        System.out.println("Username: " + username);
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, username, password);
            System.out.println("SUCCESS: TiDB Cloud connection established!");
            
            Statement stmt = conn.createStatement();
            
            // Create users table
            String createUsersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    email VARCHAR(100) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    name VARCHAR(100),
                    role VARCHAR(20) DEFAULT 'USER',
                    status VARCHAR(20) DEFAULT 'ACTIVE',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    last_login_at TIMESTAMP NULL,
                    avatar_url VARCHAR(500),
                    phone VARCHAR(20),
                    major VARCHAR(100),
                    target_school VARCHAR(200),
                    target_major VARCHAR(200),
                    study_progress DOUBLE DEFAULT 0.0,
                    total_study_time BIGINT DEFAULT 0,
                    total_questions_answered INT DEFAULT 0,
                    correct_answers_count INT DEFAULT 0,
                    accuracy_rate DOUBLE DEFAULT 0.0
                )
                """;
            
            // Create questions table
            String createQuestionsTable = """
                CREATE TABLE IF NOT EXISTS questions (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    content TEXT NOT NULL,
                    question_type VARCHAR(20) NOT NULL,
                    difficulty_level VARCHAR(10),
                    subject VARCHAR(50),
                    knowledge_point VARCHAR(100),
                    options JSON,
                    correct_answer TEXT,
                    explanation TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    is_active BOOLEAN DEFAULT TRUE,
                    usage_count INT DEFAULT 0,
                    correct_count INT DEFAULT 0,
                    accuracy_rate DOUBLE DEFAULT 0.0
                )
                """;
            
            // Create study_records table
            String createStudyRecordsTable = """
                CREATE TABLE IF NOT EXISTS study_records (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    question_id BIGINT NOT NULL,
                    answer TEXT,
                    is_correct BOOLEAN,
                    time_spent INT DEFAULT 0,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
                )
                """;
            
            System.out.println("Creating users table...");
            stmt.executeUpdate(createUsersTable);
            System.out.println("SUCCESS: users table created!");
            
            System.out.println("Creating questions table...");
            stmt.executeUpdate(createQuestionsTable);
            System.out.println("SUCCESS: questions table created!");
            
            System.out.println("Creating study_records table...");
            stmt.executeUpdate(createStudyRecordsTable);
            System.out.println("SUCCESS: study_records table created!");
            
            // Insert test data
            System.out.println("Inserting test data...");
            
            // Test user
            String insertUser = """
                INSERT INTO users (username, email, password, name, role, status) 
                VALUES ('testuser', 'test@example.com', 'password123', 'Test User', 'USER', 'ACTIVE')
                ON DUPLICATE KEY UPDATE email = email
                """;
            stmt.executeUpdate(insertUser);
            System.out.println("SUCCESS: Test user inserted!");
            
            // Test question
            String insertQuestion = """
                INSERT INTO questions (content, question_type, difficulty_level, subject, knowledge_point, correct_answer, explanation) 
                VALUES ('What is the time complexity of binary search?', 'SINGLE_CHOICE', 'MEDIUM', 'Data Structures', 'Binary Search', 'O(log n)', 'Binary search divides the search space in half each iteration.')
                ON DUPLICATE KEY UPDATE content = content
                """;
            stmt.executeUpdate(insertQuestion);
            System.out.println("SUCCESS: Test question inserted!");
            
            // Verify tables
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(database, null, "%", new String[]{"TABLE"});
            
            System.out.println("\nTables in database:");
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("- " + tableName);
            }
            
            stmt.close();
            conn.close();
            
            System.out.println("\nAll tables created successfully!");
            
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}