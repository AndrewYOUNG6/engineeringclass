package com.example.computerscience.controller;

import com.example.computerscience.entity.NotificationType;
import com.example.computerscience.entity.User;
import com.example.computerscience.entity.UserNotificationSettings;
import com.example.computerscience.entity.UserRole;
import com.example.computerscience.service.NotificationService;
import com.example.computerscience.service.UserNotificationSettingsService;
import com.example.computerscience.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 通知控制器
 * 处理用户端的通知相关请求
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private UserNotificationSettingsService settingsService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取用户通知列表（分页）
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getNotifications(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<Map<String, Object>> notifications = notificationService.getUserNotifications(userId, pageable);
            
            response.put("success", true);
            response.put("message", "获取通知列表成功");
            response.put("data", notifications.getContent());
            response.put("total", notifications.getTotalElements());
            response.put("page", notifications.getNumber());
            response.put("size", notifications.getSize());
            response.put("totalPages", notifications.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取通知列表失败", e);
            response.put("success", false);
            response.put("message", "获取通知列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取未读通知列表（分页）
     */
    @GetMapping("/unread")
    public ResponseEntity<Map<String, Object>> getUnreadNotifications(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<Map<String, Object>> notifications = notificationService.getUnreadNotifications(userId, pageable);
            
            response.put("success", true);
            response.put("message", "获取未读通知列表成功");
            response.put("data", notifications.getContent());
            response.put("total", notifications.getTotalElements());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取未读通知列表失败", e);
            response.put("success", false);
            response.put("message", "获取未读通知列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取指定类型的通知列表
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<Map<String, Object>> getNotificationsByType(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            NotificationType notificationType = NotificationType.valueOf(type.toUpperCase());
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<Map<String, Object>> notifications = notificationService.getNotificationsByType(
                userId, notificationType, pageable);
            
            response.put("success", true);
            response.put("message", "获取通知列表成功");
            response.put("data", notifications.getContent());
            response.put("total", notifications.getTotalElements());
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", "无效的通知类型: " + type);
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("获取通知列表失败", e);
            response.put("success", false);
            response.put("message", "获取通知列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Object>> getUnreadCount(@RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            long count = notificationService.getUnreadCount(userId);
            
            response.put("success", true);
            response.put("message", "获取未读数量成功");
            response.put("data", count);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取未读数量失败", e);
            response.put("success", false);
            response.put("message", "获取未读数量失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 标记通知为已读
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<Map<String, Object>> markAsRead(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = notificationService.markAsRead(id, userId);
            
            if (success) {
                response.put("success", true);
                response.put("message", "标记已读成功");
            } else {
                response.put("success", false);
                response.put("message", "标记已读失败，通知不存在或无权限");
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("标记已读失败", e);
            response.put("success", false);
            response.put("message", "标记已读失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 标记所有通知为已读
     */
    @PutMapping("/read-all")
    public ResponseEntity<Map<String, Object>> markAllAsRead(@RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            int count = notificationService.markAllAsRead(userId);
            
            response.put("success", true);
            response.put("message", "全部标记已读成功");
            response.put("data", count);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("全部标记已读失败", e);
            response.put("success", false);
            response.put("message", "全部标记已读失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取用户通知设置
     */
    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getSettings(@RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserNotificationSettings settings = settingsService.getSettings(userId);
            
            if (settings == null) {
                response.put("success", false);
                response.put("message", "获取通知设置失败");
                return ResponseEntity.status(500).body(response);
            }
            
            // 获取用户信息，判断用户角色
            Optional<User> userOpt = userService.findById(userId);
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.status(404).body(response);
            }
            
            User user = userOpt.get();
            boolean isStudent = user.getRole() == UserRole.STUDENT;
            
            Map<String, Object> settingsMap = new HashMap<>();
            settingsMap.put("systemNotificationEnabled", settings.getSystemNotificationEnabled());
            // 只有学生才返回学习提醒设置（方案B：后端根据角色过滤）
            if (isStudent) {
                settingsMap.put("learningReminderEnabled", settings.getLearningReminderEnabled());
            }
            settingsMap.put("qaReplyEnabled", settings.getQaReplyEnabled());
            settingsMap.put("commentReplyEnabled", settings.getCommentReplyEnabled());
            settingsMap.put("commentLikeEnabled", settings.getCommentLikeEnabled());
            settingsMap.put("commentDeleteEnabled", settings.getCommentDeleteEnabled());
            settingsMap.put("resourceCommentEnabled", settings.getResourceCommentEnabled());
            
            response.put("success", true);
            response.put("message", "获取通知设置成功");
            response.put("data", settingsMap);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取通知设置失败", e);
            response.put("success", false);
            response.put("message", "获取通知设置失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 更新用户通知设置
     */
    @PutMapping("/settings")
    public ResponseEntity<Map<String, Object>> updateSettings(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Map<String, Boolean> settings) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 获取用户信息，判断用户角色
            Optional<User> userOpt = userService.findById(userId);
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.status(404).body(response);
            }
            
            User user = userOpt.get();
            boolean isStudent = user.getRole() == UserRole.STUDENT;
            
            // 如果用户不是学生，移除学习提醒设置（方案B：后端根据角色过滤）
            if (!isStudent && settings.containsKey("learningReminderEnabled")) {
                settings.remove("learningReminderEnabled");
                logger.debug("非学生用户尝试更新学习提醒设置，已自动移除: userId={}, role={}", userId, user.getRole());
            }
            
            UserNotificationSettings updated = settingsService.updateSettings(userId, settings);
            
            if (updated == null) {
                response.put("success", false);
                response.put("message", "更新通知设置失败");
                return ResponseEntity.status(500).body(response);
            }
            
            Map<String, Object> settingsMap = new HashMap<>();
            settingsMap.put("systemNotificationEnabled", updated.getSystemNotificationEnabled());
            // 只有学生才返回学习提醒设置
            if (isStudent) {
                settingsMap.put("learningReminderEnabled", updated.getLearningReminderEnabled());
            }
            settingsMap.put("qaReplyEnabled", updated.getQaReplyEnabled());
            settingsMap.put("commentReplyEnabled", updated.getCommentReplyEnabled());
            settingsMap.put("commentLikeEnabled", updated.getCommentLikeEnabled());
            settingsMap.put("commentDeleteEnabled", updated.getCommentDeleteEnabled());
            settingsMap.put("resourceCommentEnabled", updated.getResourceCommentEnabled());
            
            response.put("success", true);
            response.put("message", "更新通知设置成功");
            response.put("data", settingsMap);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("更新通知设置失败", e);
            response.put("success", false);
            response.put("message", "更新通知设置失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 删除指定通知
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteNotification(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = notificationService.deleteNotification(id, userId);
            
            if (success) {
                response.put("success", true);
                response.put("message", "删除通知成功");
            } else {
                response.put("success", false);
                response.put("message", "删除通知失败，通知不存在或无权限");
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("删除通知失败", e);
            response.put("success", false);
            response.put("message", "删除通知失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}

