package com.example.computerscience.service.impl;

import com.example.computerscience.entity.Notification;
import com.example.computerscience.entity.NotificationType;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.NotificationRepository;
import com.example.computerscience.repository.UserRepository;
import com.example.computerscience.service.NotificationService;
import com.example.computerscience.service.UserNotificationSettingsService;
import com.example.computerscience.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 通知服务实现类
 */
@Service
public class NotificationServiceImpl implements NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserNotificationSettingsService userNotificationSettingsService;
    
    @Autowired(required = false)
    private NotificationWebSocketHandler webSocketHandler;
    
    @Override
    @Transactional
    public Notification createNotification(Long userId, NotificationType type, String title, String content,
                                          Long relatedId, String relatedType) {
        return createNotification(userId, type, title, content, relatedId, relatedType, null);
    }
    
    @Override
    @Transactional
    public Notification createNotification(Long userId, NotificationType type, String title, String content,
                                          Long relatedId, String relatedType, Long resourceId) {
        logger.debug("开始创建通知: userId={}, type={}, title={}, resourceId={}", userId, type, title, resourceId);
        
        // 检查用户通知设置
        if (!userNotificationSettingsService.isNotificationEnabled(userId, type)) {
            logger.debug("用户 {} 已关闭 {} 类型的通知", userId, type);
            return null;
        }
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            logger.warn("用户不存在: {}", userId);
            return null;
        }
        
        User user = userOpt.get();
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(relatedId);
        notification.setRelatedType(relatedType);
        notification.setResourceId(resourceId);  // 设置资源ID
        // 明确设置为false，确保不为NULL
        notification.setIsRead(Boolean.FALSE);
        
        Notification saved = notificationRepository.save(notification);
        logger.info("通知创建成功: notificationId={}, userId={}, type={}, title={}, resourceId={}, isRead={}", 
            saved.getId(), userId, type, title, resourceId, saved.getIsRead());
        
        // 异步推送通知
        pushNotificationToUser(userId, saved);
        
        return saved;
    }
    
    @Override
    @Transactional
    public int batchCreateNotifications(List<Long> userIds, NotificationType type, String title, String content,
                                       Long relatedId, String relatedType) {
        int count = 0;
        for (Long userId : userIds) {
            Notification notification = createNotification(userId, type, title, content, relatedId, relatedType);
            if (notification != null) {
                count++;
            }
        }
        return count;
    }
    
    @Override
    @Transactional
    public int batchCreateNotificationsOptimized(List<Long> userIds, NotificationType type, String title, String content,
                                                 Long relatedId, String relatedType, Long resourceId) {
        if (userIds == null || userIds.isEmpty()) {
            logger.debug("用户ID列表为空，跳过批量创建通知");
            return 0;
        }
        
        try {
            // 批量查询所有用户，减少数据库查询次数
            List<User> users = userRepository.findAllById(userIds);
            if (users.isEmpty()) {
                logger.warn("批量创建通知：未找到任何用户，userIds={}", userIds);
                return 0;
            }
            
            // 构建要插入的通知列表
            LocalDateTime now = LocalDateTime.now();
            List<Notification> notifications = new ArrayList<>();
            
            for (User user : users) {
                Notification notification = new Notification();
                notification.setUser(user);
                notification.setType(type);
                notification.setTitle(title);
                notification.setContent(content);
                notification.setRelatedId(relatedId);
                notification.setRelatedType(relatedType);
                notification.setResourceId(resourceId);
                notification.setIsRead(Boolean.FALSE);
                notification.setCreatedAt(now);
                notification.setUpdatedAt(now);
                
                notifications.add(notification);
            }
            
            if (notifications.isEmpty()) {
                logger.warn("批量创建通知：通知列表为空");
                return 0;
            }
            
            // 批量保存（JPA会使用批量插入，根据batch_size配置）
            List<Notification> savedNotifications = notificationRepository.saveAll(notifications);
            
            // 批量推送WebSocket通知（异步执行，不阻塞）
            savedNotifications.forEach(notification -> 
                pushNotificationToUser(notification.getUser().getId(), notification));
            
            logger.info("批量创建通知成功: type={}, count={}, totalUserIds={}, resourceId={}", 
                type, savedNotifications.size(), userIds.size(), resourceId);
            
            return savedNotifications.size();
        } catch (Exception e) {
            logger.error("批量创建通知失败: type={}, userIds.size={}, resourceId={}", 
                type, userIds.size(), resourceId, e);
            throw e;
        }
    }
    
    @Override
    public Page<Map<String, Object>> getUserNotifications(Long userId, Pageable pageable) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return Page.empty(pageable);
        }
        
        try {
            // 先尝试使用标准查询
            Page<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(
                userOpt.get(), pageable);
            
            List<Map<String, Object>> content = notifications.getContent().stream()
                .map(this::convertToMap)
                .collect(Collectors.toList());
            
            return new PageImpl<>(content, pageable, notifications.getTotalElements());
        } catch (IllegalArgumentException e) {
            // 如果因为枚举值问题失败，使用原生查询
            if (e.getMessage() != null && e.getMessage().contains("No enum constant")) {
                logger.warn("标准查询失败（包含无效枚举值），使用原生查询，用户ID: {}, 错误: {}", userId, e.getMessage());
                return getUserNotificationsWithNativeQuery(userId, pageable);
            }
            throw e;
        } catch (Exception e) {
            // 检查是否是枚举转换异常
            Throwable cause = e.getCause();
            if (cause instanceof IllegalArgumentException && 
                cause.getMessage() != null && cause.getMessage().contains("No enum constant")) {
                logger.warn("标准查询失败（包含无效枚举值），使用原生查询，用户ID: {}, 错误: {}", userId, cause.getMessage());
                return getUserNotificationsWithNativeQuery(userId, pageable);
            }
            logger.error("获取用户通知列表失败，用户ID: {}", userId, e);
            return Page.empty(pageable);
        }
    }
    
    @Override
    public Page<Map<String, Object>> getUnreadNotifications(Long userId, Pageable pageable) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return Page.empty(pageable);
        }
        
        try {
            // 使用明确处理NULL值的查询方法
            Page<Notification> notifications = notificationRepository.findUnreadByUserOrderByCreatedAtDesc(
                userOpt.get(), pageable);
            
            List<Map<String, Object>> content = notifications.getContent().stream()
                .map(this::convertToMap)
                .collect(Collectors.toList());
            
            return new PageImpl<>(content, pageable, notifications.getTotalElements());
        } catch (IllegalArgumentException e) {
            // 如果因为枚举值问题失败，使用原生查询
            if (e.getMessage() != null && e.getMessage().contains("No enum constant")) {
                logger.warn("标准查询失败（包含无效枚举值），使用原生查询，用户ID: {}, 错误: {}", userId, e.getMessage());
                return getUnreadNotificationsWithNativeQuery(userId, pageable);
            }
            throw e;
        } catch (Exception e) {
            // 检查是否是枚举转换异常
            Throwable cause = e.getCause();
            if (cause instanceof IllegalArgumentException && 
                cause.getMessage() != null && cause.getMessage().contains("No enum constant")) {
                logger.warn("标准查询失败（包含无效枚举值），使用原生查询，用户ID: {}, 错误: {}", userId, cause.getMessage());
                return getUnreadNotificationsWithNativeQuery(userId, pageable);
            }
            logger.error("获取用户未读通知列表失败，用户ID: {}", userId, e);
            return Page.empty(pageable);
        }
    }
    
    @Override
    public Page<Map<String, Object>> getNotificationsByType(Long userId, NotificationType type, Pageable pageable) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return Page.empty(pageable);
        }
        
        Page<Notification> notifications = notificationRepository.findByUserAndTypeOrderByCreatedAtDesc(
            userOpt.get(), type, pageable);
        
        List<Map<String, Object>> content = notifications.getContent().stream()
            .map(this::convertToMap)
            .collect(Collectors.toList());
        
        return new PageImpl<>(content, pageable, notifications.getTotalElements());
    }
    
    @Override
    public long getUnreadCount(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return 0;
        }
        return notificationRepository.countByUserAndIsReadFalse(userOpt.get());
    }
    
    @Override
    @Transactional
    public boolean markAsRead(Long notificationId, Long userId) {
        int updated = notificationRepository.markAsRead(notificationId, userId);
        return updated > 0;
    }
    
    @Override
    @Transactional
    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllAsRead(userId);
    }
    
    @Override
    @Transactional
    public int markAllAsReadByType(Long userId, NotificationType type) {
        return notificationRepository.markAllAsReadByType(userId, type);
    }
    
    @Override
    @Transactional
    public int deleteReadNotifications(Long userId) {
        return notificationRepository.deleteReadNotifications(userId);
    }
    
    @Override
    @Transactional
    public boolean deleteNotification(Long notificationId, Long userId) {
        Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
        if (!notificationOpt.isPresent()) {
            logger.warn("通知不存在: {}", notificationId);
            return false;
        }
        
        Notification notification = notificationOpt.get();
        // 验证用户权限：只能删除自己的通知
        if (!notification.getUser().getId().equals(userId)) {
            logger.warn("用户 {} 尝试删除他人通知 {}", userId, notificationId);
            return false;
        }
        
        notificationRepository.deleteById(notificationId);
        logger.info("通知删除成功: notificationId={}, userId={}", notificationId, userId);
        return true;
    }
    
    @Override
    @Async("notificationExecutor")
    public void pushNotificationToUser(Long userId, Notification notification) {
        if (webSocketHandler != null) {
            try {
                webSocketHandler.sendNotificationToUser(userId, notification);
            } catch (Exception e) {
                logger.error("推送通知到用户 {} 失败", userId, e);
            }
        }
    }
    
    /**
     * 使用原生SQL查询获取通知列表（容错处理无效枚举值）
     */
    private Page<Map<String, Object>> getUserNotificationsWithNativeQuery(Long userId, Pageable pageable) {
        try {
            // 查询所有通知
            List<Object[]> results = notificationRepository.findUserNotificationsNative(userId);
            long total = notificationRepository.countUserNotificationsNative(userId);
            
            // 手动分页
            int offset = (int) pageable.getOffset();
            int limit = pageable.getPageSize();
            List<Object[]> pagedResults = results.stream()
                .skip(offset)
                .limit(limit)
                .collect(Collectors.toList());
            
            // 转换为Map，处理无效的枚举值
            List<Map<String, Object>> content = convertNativeQueryResultsToMap(pagedResults);
            
            return new PageImpl<>(content, pageable, total);
        } catch (Exception e) {
            logger.error("使用原生查询获取通知列表也失败，用户ID: {}", userId, e);
            return Page.empty(pageable);
        }
    }
    
    /**
     * 使用原生SQL查询获取未读通知列表（容错处理无效枚举值）
     */
    private Page<Map<String, Object>> getUnreadNotificationsWithNativeQuery(Long userId, Pageable pageable) {
        try {
            // 查询所有未读通知
            List<Object[]> results = notificationRepository.findUnreadUserNotificationsNative(userId);
            long total = notificationRepository.countUnreadUserNotificationsNative(userId);
            
            // 手动分页
            int offset = (int) pageable.getOffset();
            int limit = pageable.getPageSize();
            List<Object[]> pagedResults = results.stream()
                .skip(offset)
                .limit(limit)
                .collect(Collectors.toList());
            
            // 转换为Map，处理无效的枚举值
            List<Map<String, Object>> content = convertNativeQueryResultsToMap(pagedResults);
            
            return new PageImpl<>(content, pageable, total);
        } catch (Exception e) {
            logger.error("使用原生查询获取未读通知列表也失败，用户ID: {}", userId, e);
            return Page.empty(pageable);
        }
    }
    
    /**
     * 将原生查询结果转换为Map（处理无效枚举值）
     */
    private List<Map<String, Object>> convertNativeQueryResultsToMap(List<Object[]> results) {
        List<Map<String, Object>> content = new ArrayList<>();
        for (Object[] row : results) {
            try {
                Map<String, Object> map = new HashMap<>();
                // 列顺序：id, user_id, type, title, content, related_id, related_type, resource_id, is_read, created_at, updated_at
                map.put("id", ((Number) row[0]).longValue());
                map.put("userId", ((Number) row[1]).longValue());
                
                // 处理type字段
                String typeStr = (String) row[2];
                try {
                    NotificationType type = NotificationType.valueOf(typeStr);
                    map.put("type", type.name());
                    map.put("typeDescription", type.getDescription());
                } catch (IllegalArgumentException e) {
                    // 无效的枚举值，映射为COMMENT_REPLY（最接近的类型）
                    logger.warn("发现无效的通知类型: {}, 映射为 COMMENT_REPLY, 通知ID: {}", typeStr, row[0]);
                    map.put("type", "COMMENT_REPLY");
                    map.put("typeDescription", "用户通知");
                }
                
                map.put("title", row[3]);
                map.put("content", row[4]);
                map.put("relatedId", row[5] != null ? ((Number) row[5]).longValue() : null);
                map.put("relatedType", row[6]);
                map.put("resourceId", row[7] != null ? ((Number) row[7]).longValue() : null);
                map.put("isRead", row[8] != null ? (Boolean) row[8] : false);
                map.put("createdAt", row[9]);
                map.put("updatedAt", row[10]);
                
                content.add(map);
            } catch (Exception e) {
                logger.warn("转换通知数据失败，跳过该通知: {}", e.getMessage());
            }
        }
        return content;
    }
    
    /**
     * 将通知实体转换为Map
     */
    private Map<String, Object> convertToMap(Notification notification) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", notification.getId());
        map.put("userId", notification.getUserId());
        map.put("type", notification.getType().name());
        map.put("typeDescription", notification.getType().getDescription());
        map.put("title", notification.getTitle());
        map.put("content", notification.getContent());
        map.put("relatedId", notification.getRelatedId());
        map.put("relatedType", notification.getRelatedType());
        map.put("resourceId", notification.getResourceId());  // 添加资源ID
        // 确保isRead始终返回布尔值，处理可能的NULL情况
        map.put("isRead", notification.getIsRead() != null ? notification.getIsRead() : false);
        map.put("createdAt", notification.getCreatedAt());
        map.put("updatedAt", notification.getUpdatedAt());
        return map;
    }
}

