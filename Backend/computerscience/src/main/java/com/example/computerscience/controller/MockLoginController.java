package com.example.computerscience.controller;

import com.example.computerscience.entity.User;
import com.example.computerscience.service.UserService;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 模拟登录控制器
 */
@RestController
@RequestMapping("/api/mock")
@CrossOrigin(origins = "*") // 允许跨域请求
public class MockLoginController {
    
    private final UserService userService = new UserService();
    
    /**
     * 模拟登录接口
     */
    @PostMapping("/login")
    public Map<String, Object> mockLogin(@RequestBody Map<String, String> loginRequest) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");
        
        Map<String, Object> response = new HashMap<>();
        
        // 模拟登录逻辑 - 不验证密码，只要用户存在就登录成功
        User user = userService.findByEmail(email).orElse(null);
        if (user != null) {
            response.put("success", true);
            response.put("message", "模拟登录成功");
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
            // 如果用户不存在，创建一个临时用户用于演示
            User tempUser = new User(
                999L,
                email,
                password,
                "LEARNER",
                "临时用户",
                "temp_avatar.jpg"
            );
            
            response.put("success", true);
            response.put("message", "模拟登录成功（临时用户）");
            response.put("user", tempUser);
            response.put("redirectPage", "/model");
        }
        
        return response;
    }
    
    /**
     * 获取所有模拟用户
     */
    @GetMapping("/users")
    public Map<String, Object> getAllMockUsers() {
        Map<String, Object> response = new HashMap<>();
        
        // 提供几个预设的测试账户
        Map<String, Object> testData = new HashMap<>();
        testData.put("learner", new User(1L, "learner@example.com", "password123", "LEARNER", "学习者", "avatar1.jpg"));
        testData.put("instructor", new User(2L, "instructor@example.com", "password123", "INSTRUCTOR", "指导者", "avatar2.jpg"));
        testData.put("admin", new User(3L, "admin@example.com", "password123", "ADMIN", "管理者", "avatar3.jpg"));
        
        response.put("success", true);
        response.put("message", "获取模拟用户成功");
        response.put("data", testData);
        
        return response;
    }
}