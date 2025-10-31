package com.example.computerscience.controller;

import com.example.computerscience.annotation.RequiresPermission;
import com.example.computerscience.entity.User;
import com.example.computerscience.entity.UserRole;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // 允许跨域请求
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 登录接口
     */
    @PostMapping("/login")
    @RequiresPermission(resource = "/api/auth/login", action = "READ")
    public Map<String, Object> login(@RequestBody Map<String, String> loginRequest) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");
        
        Map<String, Object> response = new HashMap<>();
        
        User user = null;
        try {
            user = userService.login(email, password);
        } catch (RuntimeException e) {
            // 登录失败，user保持为null
        }
        if (user != null) {
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("user", user);
            
            // 根据角色确定跳转页面
            String redirectPage = "/model";
            switch (user.getRole()) {
                case STUDENT:
                    redirectPage = "/model";
                    break;
                case TEACHER:
                    redirectPage = "/instructor";
                    break;
                case ADMIN:
                    redirectPage = "/admin";
                    break;
            }
            response.put("redirectPage", redirectPage);
        } else {
            response.put("success", false);
            response.put("message", "邮箱或密码错误");
        }
        
        return response;
    }
    
    /**
     * 注册接口
     */
    @PostMapping("/register")
    @RequiresPermission(resource = "/api/auth/register", action = "WRITE")
    public Map<String, Object> register(@RequestBody Map<String, String> registerRequest) {
        String email = registerRequest.get("email");
        String password = registerRequest.get("password");
        String name = registerRequest.get("name");
        String role = registerRequest.get("role");
        
        Map<String, Object> response = new HashMap<>();
        
        // 简单验证
        if (email == null || email.isEmpty() || password == null || password.isEmpty() || 
            name == null || name.isEmpty() || role == null || role.isEmpty()) {
            response.put("success", false);
            response.put("message", "请填写所有必填字段");
            return response;
        }
        
        // 创建用户对象
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);
        user.setName(name);
        user.setUsername(email); // 使用邮箱作为用户名
        
        // 设置角色
        try {
            // 将前端传来的角色名称映射到对应的枚举值
            String roleUpper = role.toUpperCase();
            switch (roleUpper) {
                case "LEARNER":
                    user.setRole(UserRole.STUDENT); // learner映射到STUDENT
                    break;
                case "INSTRUCTOR":
                    user.setRole(UserRole.TEACHER); // instructor映射到TEACHER
                    break;
                case "ADMIN":
                    user.setRole(UserRole.ADMIN); // admin映射到ADMIN
                    break;
                default:
                    user.setRole(UserRole.valueOf(roleUpper));
            }
        } catch (IllegalArgumentException e) {
            user.setRole(UserRole.STUDENT); // 默认角色
        }
        
        boolean result = false;
        String errorMessage = "";
        try {
            System.out.println("尝试注册用户: " + email + ", 角色: " + role);
            userService.registerUser(user);
            result = true;
            System.out.println("用户注册成功: " + email);
        } catch (RuntimeException e) {
            result = false;
            errorMessage = e.getMessage();
            System.err.println("用户注册失败: " + email + ", 错误: " + errorMessage);
            e.printStackTrace();
        }
        if (result) {
            response.put("success", true);
            response.put("message", "注册成功");
        } else {
            response.put("success", false);
            // 根据具体的错误消息返回相应的提示
            if (errorMessage.contains("邮箱")) {
                response.put("message", "该邮箱已被注册");
            } else if (errorMessage.contains("用户名")) {
                response.put("message", "该用户名已被使用");
            } else {
                response.put("message", "注册失败：" + errorMessage);
            }
        }
        
        return response;
    }
    
    /**
     * 忘记密码接口
     */
    @PostMapping("/forgot-password")
    @RequiresPermission(resource = "/api/auth/forgot-password", action = "WRITE")
    public Map<String, Object> forgotPassword(@RequestBody Map<String, String> forgotPasswordRequest) {
        String email = forgotPasswordRequest.get("email");
        String newPassword = forgotPasswordRequest.get("newPassword");
        
        Map<String, Object> response = new HashMap<>();
        
        // 简单验证
        if (email == null || email.isEmpty() || newPassword == null || newPassword.isEmpty()) {
            response.put("success", false);
            response.put("message", "请填写所有必填字段");
            return response;
        }
        
        boolean result = false;
        try {
            result = userService.resetPassword(email, newPassword);
        } catch (RuntimeException e) {
            result = false;
        }
        if (result) {
            response.put("success", true);
            response.put("message", "密码重置成功");
        } else {
            response.put("success", false);
            response.put("message", "该邮箱未注册");
        }
        
        return response;
    }
    
    /**
     * 获取所有用户信息（管理员功能）
     */
    @GetMapping("/users")
    @RequiresPermission(resource = "/api/auth/users", action = "READ")
    public Map<String, Object> getAllUsers() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 获取所有用户数据（不包含密码）
            response.put("success", true);
            response.put("message", "获取用户列表成功");
            response.put("users", userService.findAllUsers());
            response.put("total", userService.countUsers());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户列表失败: " + e.getMessage());
        }
        
        return response;
    }
    
    /**
     * 获取用户统计信息
     */
    @GetMapping("/users/stats")
    @RequiresPermission(resource = "/api/auth/users/stats", action = "READ")
    public Map<String, Object> getUserStats() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            response.put("success", true);
            response.put("message", "获取用户统计成功");
            response.put("totalUsers", userService.countUsers());
            response.put("activeUsers", userService.countActiveUsers());
            response.put("usersByRole", userService.countUsersByRole());
            response.put("recentUsers", userService.findRecentUsers(5));
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户统计失败: " + e.getMessage());
        }
        
        return response;
    }
}