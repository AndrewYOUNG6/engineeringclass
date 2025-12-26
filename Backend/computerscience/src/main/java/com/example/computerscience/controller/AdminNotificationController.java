package com.example.computerscience.controller;

import com.example.computerscience.entity.SystemNotification;
import com.example.computerscience.service.SystemNotificationService;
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
 * 管理员通知控制器
 * 处理管理员端的通知管理请求
 */
@RestController
@RequestMapping("/api/admin/notifications")
public class AdminNotificationController {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminNotificationController.class);
    
    @Autowired
    private SystemNotificationService systemNotificationService;
    
    /**
     * 发布系统通知
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> publishNotification(
            @RequestHeader("X-User-Id") Long adminId,
            @RequestBody Map<String, Object> request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            String title = (String) request.get("title");
            String content = (String) request.get("content");
            String targetTypeStr = (String) request.get("targetType");
            @SuppressWarnings("unchecked")
            List<Long> targetUserIds = (List<Long>) request.get("targetUserIds");
            
            // 验证必填字段
            if (title == null || title.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "通知标题不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "通知内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (targetTypeStr == null) {
                response.put("success", false);
                response.put("message", "目标类型不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            SystemNotification.TargetType targetType;
            try {
                targetType = SystemNotification.TargetType.valueOf(targetTypeStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                response.put("success", false);
                response.put("message", "无效的目标类型: " + targetTypeStr);
                return ResponseEntity.badRequest().body(response);
            }
            
            // 如果是指定用户，必须提供用户ID列表
            if (targetType == SystemNotification.TargetType.SPECIFIC_USER) {
                if (targetUserIds == null || targetUserIds.isEmpty()) {
                    response.put("success", false);
                    response.put("message", "指定用户类型必须提供用户ID列表");
                    return ResponseEntity.badRequest().body(response);
                }
            }
            
            SystemNotification notification = systemNotificationService.publishNotification(
                adminId, title, content, targetType, targetUserIds);
            
            if (notification == null) {
                response.put("success", false);
                response.put("message", "发布通知失败");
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
            response.put("message", "发布通知成功");
            response.put("data", notificationMap);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("发布通知失败", e);
            response.put("success", false);
            response.put("message", "发布通知失败: " + e.getMessage());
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
}

