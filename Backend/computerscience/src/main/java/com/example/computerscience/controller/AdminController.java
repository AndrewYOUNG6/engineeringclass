package com.example.computerscience.controller;

import com.example.computerscience.entity.User;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员控制器
 * 提供管理员相关的API接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    /**
     * 获取所有用户信息（管理员功能）
     * 支持分页、搜索和筛选
     * 路径：GET /api/admin/users
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsers(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        
        Map<String, Object> response = new HashMap<>();

        // 检查认证
        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "请先登录");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        try {
            // 验证用户是否存在并检查权限
            Long userId = Long.parseLong(userIdStr.trim());
            User currentUser = userService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            // 检查是否为管理员
            if (currentUser.getRole() != com.example.computerscience.entity.UserRole.ADMIN) {
                response.put("success", false);
                response.put("message", "需要管理员权限");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            // 获取分页用户数据（不包含密码）
            Page<User> userPage = userService.findUsersWithPaginationAndFilters(page, size, sortBy, sortDir, search,
                    role, status);

            response.put("success", true);
            response.put("data", userPage);
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "无效的用户ID");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("不存在")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}









