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
        
        Page<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(
            userOpt.get(), pageable);
        
        List<Map<String, Object>> content = notifications.getContent().stream()
            .map(this::convertToMap)
            .collect(Collectors.toList());
        
        return new PageImpl<>(content, pageable, notifications.getTotalElements());
    }
    
    @Override
    public Page<Map<String, Object>> getUnreadNotifications(Long userId, Pageable pageable) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return Page.empty(pageable);
        }
        
        // 使用明确处理NULL值的查询方法
        Page<Notification> notifications = notificationRepository.findUnreadByUserOrderByCreatedAtDesc(
            userOpt.get(), pageable);
        
        List<Map<String, Object>> content = notifications.getContent().stream()
            .map(this::convertToMap)
            .collect(Collectors.toList());
        
        return new PageImpl<>(content, pageable, notifications.getTotalElements());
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

