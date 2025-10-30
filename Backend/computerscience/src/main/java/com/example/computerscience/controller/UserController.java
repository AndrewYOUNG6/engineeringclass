package com.example.computerscience.controller;

import com.example.computerscience.annotation.RequiresPermission;
import com.example.computerscience.entity.User;
import com.example.computerscience.service.UserService;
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
    
    private final UserService userService = new UserService();
    
    /**
     * 登录接口
     */
    @PostMapping("/login")
    @RequiresPermission(resource = "/api/auth/login", action = "READ")
    public Map<String, Object> login(@RequestBody Map<String, String> loginRequest) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");
        
        Map<String, Object> response = new HashMap<>();
        
        User user = userService.login(email, password);
        if (user != null) {
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("user", user);
            
            // 根据角色确定跳转页面
            String redirectPage = "/model";
            switch (user.getRole()) {
                case "LEARNER":
                    redirectPage = "/model";
                    break;
                case "INSTRUCTOR":
                    redirectPage = "/instructor";
                    break;
                case "ADMIN":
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
        
        boolean result = userService.register(email, password, name, role);
        if (result) {
            response.put("success", true);
            response.put("message", "注册成功");
        } else {
            response.put("success", false);
            response.put("message", "该邮箱已被注册");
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
        
        boolean result = userService.resetPassword(email, newPassword);
        if (result) {
            response.put("success", true);
            response.put("message", "密码重置成功");
        } else {
            response.put("success", false);
            response.put("message", "该邮箱未注册");
        }
        
        return response;
    }
}