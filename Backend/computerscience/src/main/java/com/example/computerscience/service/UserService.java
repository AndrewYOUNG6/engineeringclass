package com.example.computerscience.service;

import com.example.computerscience.entity.User;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 用户服务类
 */
public class UserService {
    // 模拟数据库存储
    private static final Map<String, User> userDatabase = new HashMap<>();
    
    // 初始化一些测试用户
    static {
        userDatabase.put("learner@example.com", new User(1L, "learner@example.com", "password123", "LEARNER", "学习者", "avatar1.jpg"));
        userDatabase.put("instructor@example.com", new User(2L, "instructor@example.com", "password123", "INSTRUCTOR", "指导者", "avatar2.jpg"));
        userDatabase.put("admin@example.com", new User(3L, "admin@example.com", "password123", "ADMIN", "管理者", "avatar3.jpg"));
    }
    
    /**
     * 用户登录
     * @param email 邮箱
     * @param password 密码
     * @return 用户对象或null
     */
    public User login(String email, String password) {
        User user = userDatabase.get(email);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
    
    /**
     * 用户注册
     * @param email 邮箱
     * @param password 密码
     * @param name 姓名
     * @param role 角色
     * @return 注册结果
     */
    public boolean register(String email, String password, String name, String role) {
        if (userDatabase.containsKey(email)) {
            return false; // 用户已存在
        }
        
        // 创建新用户，默认头像
        User newUser = new User(
            (long) (userDatabase.size() + 1),
            email,
            password,
            role,
            name,
            "default_avatar.jpg"
        );
        
        userDatabase.put(email, newUser);
        return true;
    }
    
    /**
     * 根据邮箱查找用户
     * @param email 邮箱
     * @return 用户对象
     */
    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(userDatabase.get(email));
    }
    
    /**
     * 重置密码
     * @param email 邮箱
     * @param newPassword 新密码
     * @return 重置结果
     */
    public boolean resetPassword(String email, String newPassword) {
        User user = userDatabase.get(email);
        if (user != null) {
            user.setPassword(newPassword);
            return true;
        }
        return false;
    }
}