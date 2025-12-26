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
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    @Transactional
    public SystemNotification publishNotification(Long adminId, String title, String content,
                                                   SystemNotification.TargetType targetType, List<Long> targetUserIds) {
        Optional<User> adminOpt = userRepository.findById(adminId);
        if (!adminOpt.isPresent()) {
            logger.warn("管理员不存在: {}", adminId);
            return null;
        }
        
        SystemNotification systemNotification = new SystemNotification();
        systemNotification.setAdmin(adminOpt.get());
        systemNotification.setTitle(title);
        systemNotification.setContent(content);
        systemNotification.setTargetType(targetType);
        
        // 获取目标用户列表
        List<Long> userIds = getTargetUserIds(targetType, targetUserIds);
        
        // 序列化用户ID列表
        if (targetType == SystemNotification.TargetType.SPECIFIC_USER && targetUserIds != null) {
            try {
                systemNotification.setTargetUserIds(objectMapper.writeValueAsString(targetUserIds));
            } catch (JsonProcessingException e) {
                logger.error("序列化用户ID列表失败", e);
            }
        }
        
        // 保存系统通知记录
        SystemNotification saved = systemNotificationRepository.save(systemNotification);
        
        // 批量创建通知
        int sentCount = notificationService.batchCreateNotifications(
            userIds,
            NotificationType.SYSTEM,
            title,
            content,
            saved.getId(),
            "SYSTEM_NOTIFICATION"
        );
        
        // 更新发送数量
        saved.setSentCount(sentCount);
        saved = systemNotificationRepository.save(saved);
        
        logger.info("系统通知已发送给 {} 个用户", sentCount);
        
        return saved;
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
    
    /**
     * 根据目标类型获取用户ID列表
     */
    private List<Long> getTargetUserIds(SystemNotification.TargetType targetType, List<Long> specificUserIds) {
        List<Long> userIds = new ArrayList<>();
        
        switch (targetType) {
            case ALL:
                // 获取所有用户
                List<User> allUsers = userRepository.findAll();
                userIds = allUsers.stream().map(User::getId).collect(Collectors.toList());
                break;
            case ALL_TEACHERS:
                // 获取所有教师
                List<User> teachers = userRepository.findByRole(UserRole.TEACHER);
                userIds = teachers.stream().map(User::getId).collect(Collectors.toList());
                break;
            case ALL_STUDENTS:
                // 获取所有学生
                List<User> students = userRepository.findByRole(UserRole.STUDENT);
                userIds = students.stream().map(User::getId).collect(Collectors.toList());
                break;
            case SPECIFIC_USER:
                // 指定用户
                if (specificUserIds != null) {
                    userIds = specificUserIds;
                }
                break;
        }
        
        return userIds;
    }
}

