# TiDB Cloud连接指南

## 🎯 目标
将项目从Redis缓存模式扩展到完整的TiDB Cloud数据库支持，实现数据持久化存储。

## 📋 准备工作

### 1. TiDB Cloud集群信息
连接TiDB Cloud需要以下信息：
- **主机地址** (Host): 从TiDB Cloud控制台获取
- **端口** (Port): 通常为4000
- **用户名** (Username): 数据库用户名
- **密码** (Password): 数据库密码
- **数据库名** (Database): 要连接的数据库名称

### 2. 安全设置
- 确保TiDB Cloud集群允许你的IP地址访问
- 配置SSL/TLS连接（推荐）

## 🔧 配置步骤

### 步骤1: 更新application.yml
在配置文件中添加TiDB Cloud连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://{host}:{port}/{database}?useSSL=true&requireSSL=true&serverTimezone=UTC
    username: {username}
    password: {password}
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

### 步骤2: 启用JPA自动配置
移除之前的exclude配置，让Spring Boot自动配置数据源和JPA。

### 步骤3: 创建实体类
为考研平台创建数据库实体类：
- User（用户）
- Course（课程）
- Question（题目）
- Exam（考试）
- StudyRecord（学习记录）

### 步骤4: 创建Repository接口
使用Spring Data JPA创建数据访问层。

### 步骤5: 测试连接
创建测试类验证TiDB Cloud连接是否正常。

## 🚀 实体类设计

### 用户实体 (User)
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "phone_number")
    private String phoneNumber;
    
    @Enumerated(EnumType.STRING)
    private UserRole role;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 构造函数、getter、setter
}
```

### 课程实体 (Course)
```java
@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "difficulty_level")
    private Integer difficultyLevel;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    // 构造函数、getter、setter
}
```

### 题目实体 (Question)
```java
@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;
    
    @Column(name = "question_type")
    @Enumerated(EnumType.STRING)
    private QuestionType questionType;
    
    @ElementCollection
    @CollectionTable(name = "question_options", joinColumns = @JoinColumn(name = "question_id"))
    @MapKeyColumn(name = "option_key")
    @Column(name = "option_value")
    private Map<String, String> options;
    
    @Column(name = "correct_answer")
    private String correctAnswer;
    
    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;
    
    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;
    
    // 构造函数、getter、setter
}
```

### 学习记录实体 (StudyRecord)
```java
@Entity
@Table(name = "study_records")
public class StudyRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;
    
    @Column(name = "user_answer")
    private String userAnswer;
    
    @Column(name = "is_correct")
    private Boolean isCorrect;
    
    @Column(name = "answered_at")
    private LocalDateTime answeredAt;
    
    @Column(name = "time_spent")
    private Integer timeSpent; // 答题用时（秒）
    
    // 构造函数、getter、setter
}
```

## 🔄 缓存与数据库集成

### 缓存策略
1. **用户缓存**: 用户基本信息缓存30分钟
2. **题目缓存**: 热门题目缓存1小时
3. **学习记录**: 最近学习记录缓存15分钟
4. **统计数据**: 学习统计缓存30分钟

### 数据一致性
- 使用Spring Cache注解管理缓存
- 数据更新时同步清除相关缓存
- 设置合理的缓存过期时间

## 🧪 测试连接

### 连接测试
```java
@SpringBootTest
public class TiDBConnectionTest {
    
    @Autowired
    private DataSource dataSource;
    
    @Test
    public void testConnection() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertTrue(connection.isValid(5));
            System.out.println("TiDB Cloud连接成功！");
        }
    }
}
```

### 数据操作测试
```java
@SpringBootTest
public class UserRepositoryTest {
    
    @Autowired
    private UserRepository userRepository;
    
    @Test
    public void testUserCRUD() {
        // 创建用户
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("encrypted_password");
        
        User savedUser = userRepository.save(user);
        assertNotNull(savedUser.getId());
        
        // 查询用户
        Optional<User> foundUser = userRepository.findById(savedUser.getId());
        assertTrue(foundUser.isPresent());
        
        // 更新用户
        foundUser.get().setEmail("newemail@example.com");
        userRepository.save(foundUser.get());
        
        // 删除用户
        userRepository.deleteById(savedUser.getId());
        assertFalse(userRepository.findById(savedUser.getId()).isPresent());
    }
}
```

## ⚠️ 注意事项

1. **连接安全**: 使用SSL连接，不要在代码中硬编码密码
2. **性能优化**: 合理设计索引，避免全表扫描
3. **连接池**: 配置合适的连接池参数
4. **错误处理**: 添加数据库连接异常处理
5. **监控**: 监控数据库连接状态和性能指标

## 🔧 故障排除

### 连接失败
1. 检查网络连接和防火墙设置
2. 验证TiDB Cloud集群状态
3. 确认用户名和密码正确
4. 检查IP白名单配置

### 性能问题
1. 优化SQL查询语句
2. 添加合适的索引
3. 调整连接池配置
4. 使用读写分离（如支持）

## 📚 下一步计划

1. ✅ 完成TiDB Cloud连接配置
2. 🔄 创建实体类和Repository
3. 🔄 实现业务逻辑层
4. 🔄 集成缓存与数据库
5. 🔄 添加API接口
6. 🔄 测试数据一致性