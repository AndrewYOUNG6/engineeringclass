package com.example.computerscience.controller;

import com.example.computerscience.annotation.RequiresPermission;
import com.example.computerscience.entity.User;
import com.example.computerscience.entity.UserRole;
import com.example.computerscience.entity.UserStatus;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/auth")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 登录接口
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginRequest) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");
        
        Map<String, Object> response = new HashMap<>();
        
        // 参数验证
        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            response.put("success", false);
            response.put("message", "邮箱和密码不能为空");
            return response;
        }
        
        User user = null;
        String errorMessage = null;
        try {
            user = userService.login(email, password);
        } catch (RuntimeException e) {
            // 记录异常信息，便于调试
            errorMessage = e.getMessage();
            System.err.println("登录失败: " + email + ", 错误: " + errorMessage);
            e.printStackTrace();
            // 登录失败，user保持为null
        } catch (Exception e) {
            // 捕获其他异常
            errorMessage = e.getMessage();
            System.err.println("登录异常: " + email + ", 错误: " + errorMessage);
            e.printStackTrace();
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
            // 根据错误信息返回更具体的提示
            if (errorMessage != null && errorMessage.contains("不存在")) {
                response.put("message", "用户不存在");
            } else if (errorMessage != null && errorMessage.contains("密码")) {
                response.put("message", "密码错误");
            } else if (errorMessage != null && errorMessage.contains("状态")) {
                response.put("message", "用户状态异常，无法登录");
            } else {
                response.put("message", "邮箱或密码错误");
            }
        }
        
        return response;
    }
    
    /**
     * 注册接口
     */
    @PostMapping("/register")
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
     * 支持分页、搜索和筛选
     */
    @GetMapping("/users")
    @RequiresPermission(resource = "/api/auth/users", action = "READ")
    public Map<String, Object> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 获取分页用户数据（不包含密码）
            Page<User> userPage = userService.findUsersWithPaginationAndFilters(page, size, sortBy, sortDir, search, role, status);
            
            response.put("success", true);
            response.put("data", userPage);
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
            Map<String, Long> usersByRole = userService.countUsersByRole();
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", userService.countUsers());
            stats.put("activeUsers", userService.countActiveUsers());
            stats.put("studentUsers", usersByRole.getOrDefault("STUDENT", 0L));
            stats.put("teacherUsers", usersByRole.getOrDefault("TEACHER", 0L));
            
            response.put("success", true);
            response.put("data", stats);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户统计失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 更新用户状态（管理员功能）
     */
    @PutMapping("/users/{userId}/status")
    @RequiresPermission(resource = "/api/auth/users/status", action = "UPDATE")
    public Map<String, Object> updateUserStatus(@PathVariable Long userId, @RequestBody Map<String, String> statusRequest) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String statusStr = statusRequest.get("status");
            if (statusStr == null || statusStr.isEmpty()) {
                response.put("success", false);
                response.put("message", "状态不能为空");
                return response;
            }
            
            // 将前端状态值映射到后端枚举值
            UserStatus status;
            switch (statusStr.toLowerCase()) {
                case "active":
                    status = UserStatus.ACTIVE;
                    break;
                case "inactive":
                    status = UserStatus.INACTIVE;
                    break;
                case "banned":
                case "suspended":
                    status = UserStatus.SUSPENDED;
                    break;
                default:
                    response.put("success", false);
                    response.put("message", "无效的状态值");
                    return response;
            }
            
            userService.updateUserStatus(userId, status);
            response.put("success", true);
            response.put("message", "用户状态更新成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新用户状态失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 删除用户（管理员功能）
     */
    @DeleteMapping("/users/{userId}")
    @RequiresPermission(resource = "/api/auth/users", action = "DELETE")
    public Map<String, Object> deleteUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean result = userService.deleteUser(userId);
            if (result) {
                response.put("success", true);
                response.put("message", "用户删除成功");
            } else {
                response.put("success", false);
                response.put("message", "用户不存在");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除用户失败: " + e.getMessage());
        }
        
        return response;
    }
}
