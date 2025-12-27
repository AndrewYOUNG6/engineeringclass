package com.example.computerscience.service.impl;

import com.example.computerscience.entity.*;
import com.example.computerscience.repository.*;
import com.example.computerscience.service.NotificationService;
import com.example.computerscience.service.SystemNotificationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 系统通知服务实现类
 */
@Service
public class SystemNotificationServiceImpl implements SystemNotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(SystemNotificationServiceImpl.class);
    
    @Autowired
    private SystemNotificationRepository systemNotificationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private UserNotificationSettingsRepository userNotificationSettingsRepository;
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    @Transactional
    public SystemNotification publishNotification(Long adminId, String title, String content) {
        Optional<User> adminOpt = userRepository.findById(adminId);
        if (!adminOpt.isPresent()) {
            logger.warn("管理员不存在: {}", adminId);
            return null;
        }
        
        // 获取所有用户ID
        List<User> allUsers = userRepository.findAll();
        if (allUsers.isEmpty()) {
            logger.warn("系统中没有用户");
            return null;
        }
        
        List<Long> allUserIds = allUsers.stream()
            .map(User::getId)
            .collect(Collectors.toList());
        
        // 在数据库层面过滤出开启系统通知的用户ID（方案四优化）
        List<Long> enabledUserIds = userNotificationSettingsRepository
            .findEnabledUserIdsForSystemNotification(allUserIds);
        
        if (enabledUserIds.isEmpty()) {
            logger.warn("没有开启系统通知的用户");
            return null;
        }
        
        SystemNotification systemNotification = new SystemNotification();
        systemNotification.setAdmin(adminOpt.get());
        systemNotification.setTitle(title);
        systemNotification.setContent(content);
        systemNotification.setTargetType(SystemNotification.TargetType.ALL); // 固定为ALL
        
        // 保存系统通知记录
        SystemNotification saved = systemNotificationRepository.save(systemNotification);
        
        // 使用优化后的批量创建通知方法（批量插入）
        int sentCount = notificationService.batchCreateNotificationsOptimized(
            enabledUserIds,
            NotificationType.SYSTEM,
            title,
            content,
            saved.getId(),
            "SYSTEM_NOTIFICATION",
            null // 系统通知不需要resourceId
        );
        
        // 更新发送数量
        saved.setSentCount(sentCount);
        saved = systemNotificationRepository.save(saved);
        
        logger.info("系统通知（公告）已发送给 {} 个用户，总用户数: {}", sentCount, allUserIds.size());
        
        return saved;
    }
    
    @Override
    @Transactional
    public boolean deleteAnnouncement(Long notificationId) {
        try {
            Optional<SystemNotification> notificationOpt = systemNotificationRepository.findById(notificationId);
            if (!notificationOpt.isPresent()) {
                logger.warn("系统通知不存在: {}", notificationId);
                return false;
            }
            
            SystemNotification notification = notificationOpt.get();
            
            // 删除所有用户接收到的该通知（级联删除）
            int deletedCount = notificationRepository.deleteByRelatedIdAndRelatedTypeAndType(
                notification.getId(),
                "SYSTEM_NOTIFICATION",
                NotificationType.SYSTEM
            );
            
            // 删除系统通知记录
            systemNotificationRepository.deleteById(notificationId);
            
            logger.info("系统通知（公告）已删除: notificationId={}, 同时删除了 {} 条用户通知", 
                notificationId, deletedCount);
            
            return true;
        } catch (Exception e) {
            logger.error("删除系统通知（公告）失败: notificationId={}", notificationId, e);
            return false;
        }
    }
    
    @Override
    public Page<SystemNotification> getSystemNotifications(Pageable pageable) {
        return systemNotificationRepository.findAllByOrderByCreatedAtDesc(pageable);
    }
    
    @Override
    public Page<SystemNotification> getSystemNotificationsByAdmin(Long adminId, Pageable pageable) {
        return systemNotificationRepository.findByAdminIdOrderByCreatedAtDesc(adminId, pageable);
    }
    
    @Override
    public Map<String, Object> getNotificationStats(Long notificationId) {
        Optional<SystemNotification> notificationOpt = systemNotificationRepository.findById(notificationId);
        if (!notificationOpt.isPresent()) {
            return null;
        }
        
        SystemNotification notification = notificationOpt.get();
        Map<String, Object> stats = new HashMap<>();
        stats.put("id", notification.getId());
        stats.put("title", notification.getTitle());
        stats.put("targetType", notification.getTargetType().name());
        stats.put("targetTypeDescription", notification.getTargetType().getDescription());
        stats.put("sentCount", notification.getSentCount());
        stats.put("createdAt", notification.getCreatedAt());
        
        return stats;
    }
    
}

