package com.example.computerscience.controller;

import com.example.computerscience.entity.User;
import com.example.computerscience.entity.UserRole;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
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
    
    @Autowired
    private UserService userService;
    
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
            // 如果用户不存在，创建一个临时用户用于演示
            User tempUser = new User();
            tempUser.setId(999L);
            tempUser.setEmail(email);
            tempUser.setPassword(password);
            tempUser.setRole(UserRole.STUDENT);
            tempUser.setName("临时用户");
            tempUser.setAvatar("temp_avatar.jpg");
            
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
        
        User learner = new User();
        learner.setId(1L);
        learner.setEmail("learner@example.com");
        learner.setPassword("password123");
        learner.setRole(UserRole.STUDENT);
        learner.setName("学习者");
        learner.setAvatar("avatar1.jpg");
        testData.put("learner", learner);
        
        User instructor = new User();
        instructor.setId(2L);
        instructor.setEmail("instructor@example.com");
        instructor.setPassword("password123");
        instructor.setRole(UserRole.TEACHER);
        instructor.setName("指导者");
        instructor.setAvatar("avatar2.jpg");
        testData.put("instructor", instructor);
        
        User admin = new User();
        admin.setId(3L);
        admin.setEmail("admin@example.com");
        admin.setPassword("password123");
        admin.setRole(UserRole.ADMIN);
        admin.setName("管理者");
        admin.setAvatar("avatar3.jpg");
        testData.put("admin", admin);
        
        response.put("success", true);
        response.put("message", "获取模拟用户成功");
        response.put("data", testData);
        
        return response;
    }
}