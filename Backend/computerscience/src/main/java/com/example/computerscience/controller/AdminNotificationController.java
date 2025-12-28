package com.example.computerscience.controller;

import com.example.computerscience.entity.SystemNotification;
import com.example.computerscience.service.SystemNotificationService;
import com.example.computerscience.util.NotificationDataCleanupUtil;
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
import java.util.List;
import java.util.Map;

/**
 * 管理员公告控制器
 * 处理管理员端的公告管理请求（系统通知）
 */
@RestController
@RequestMapping("/api/admin/notifications")
public class AdminNotificationController {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminNotificationController.class);
    
    @Autowired
    private SystemNotificationService systemNotificationService;
    
    @Autowired
    private NotificationDataCleanupUtil notificationDataCleanupUtil;
    
    /**
     * 发布系统通知（公告）
     * 发送给所有开启系统通知的用户（包括教师和学生）
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> publishNotification(
            @RequestHeader("X-User-Id") Long adminId,
            @RequestBody Map<String, Object> request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            String title = (String) request.get("title");
            String content = (String) request.get("content");
            
            // 验证必填字段
            if (title == null || title.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "公告标题不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "公告内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            SystemNotification notification = systemNotificationService.publishNotification(
                adminId, title, content);
            
            if (notification == null) {
                response.put("success", false);
                response.put("message", "发布公告失败");
                return ResponseEntity.status(500).body(response);
            }
            
            Map<String, Object> notificationMap = new HashMap<>();
            notificationMap.put("id", notification.getId());
            notificationMap.put("title", notification.getTitle());
            notificationMap.put("content", notification.getContent());
            notificationMap.put("targetType", notification.getTargetType().name());
            notificationMap.put("targetTypeDescription", notification.getTargetType().getDescription());
            notificationMap.put("sentCount", notification.getSentCount());
            notificationMap.put("createdAt", notification.getCreatedAt());
            
            response.put("success", true);
            response.put("message", "发布公告成功");
            response.put("data", notificationMap);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("发布公告失败", e);
            response.put("success", false);
            response.put("message", "发布公告失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 删除系统通知（公告）
     * 同时删除所有用户接收到的该通知
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteAnnouncement(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = systemNotificationService.deleteAnnouncement(id);
            
            if (success) {
                response.put("success", true);
                response.put("message", "删除公告成功");
            } else {
                response.put("success", false);
                response.put("message", "删除公告失败，公告不存在");
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("删除公告失败", e);
            response.put("success", false);
            response.put("message", "删除公告失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取系统通知发布记录（分页）
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getSystemNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<SystemNotification> notifications = systemNotificationService.getSystemNotifications(pageable);
            
            List<Map<String, Object>> notificationList = notifications.getContent().stream()
                .map(notification -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", notification.getId());
                    map.put("adminId", notification.getAdminId());
                    map.put("title", notification.getTitle());
                    map.put("content", notification.getContent());
                    map.put("targetType", notification.getTargetType().name());
                    map.put("targetTypeDescription", notification.getTargetType().getDescription());
                    map.put("sentCount", notification.getSentCount());
                    map.put("createdAt", notification.getCreatedAt());
                    return map;
                })
                .collect(java.util.stream.Collectors.toList());
            
            response.put("success", true);
            response.put("message", "获取通知记录成功");
            response.put("data", notificationList);
            response.put("total", notifications.getTotalElements());
            response.put("page", notifications.getNumber());
            response.put("size", notifications.getSize());
            response.put("totalPages", notifications.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取通知记录失败", e);
            response.put("success", false);
            response.put("message", "获取通知记录失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取系统通知统计信息
     */
    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Object>> getNotificationStats(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, Object> stats = systemNotificationService.getNotificationStats(id);
            
            if (stats == null) {
                response.put("success", false);
                response.put("message", "通知不存在");
                return ResponseEntity.status(404).body(response);
            }
            
            response.put("success", true);
            response.put("message", "获取统计信息成功");
            response.put("data", stats);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取统计信息失败", e);
            response.put("success", false);
            response.put("message", "获取统计信息失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 检查无效的通知类型（数据清理工具）
     */
    @GetMapping("/cleanup/check")
    public ResponseEntity<Map<String, Object>> checkInvalidNotificationTypes() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            int invalidCount = notificationDataCleanupUtil.checkInvalidNotificationTypes();
            String details = notificationDataCleanupUtil.getInvalidNotificationDetails();
            
            response.put("success", true);
            response.put("message", "检查完成");
            response.put("invalidCount", invalidCount);
            response.put("details", details);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("检查无效通知类型失败", e);
            response.put("success", false);
            response.put("message", "检查失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 清理无效的通知类型（数据清理工具）
     * 将 RESOURCE_COMMENT 更新为 COMMENT_REPLY
     */
    @PostMapping("/cleanup/execute")
    public ResponseEntity<Map<String, Object>> cleanupInvalidNotificationTypes() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            int cleanedCount = notificationDataCleanupUtil.cleanupInvalidNotificationTypes();
            
            response.put("success", true);
            response.put("message", "清理完成");
            response.put("cleanedCount", cleanedCount);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("清理无效通知类型失败", e);
            response.put("success", false);
            response.put("message", "清理失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}

