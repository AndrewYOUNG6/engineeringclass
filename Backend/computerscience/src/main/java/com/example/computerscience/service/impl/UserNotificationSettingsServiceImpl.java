package com.example.computerscience.service.impl;

import com.example.computerscience.entity.NotificationType;
import com.example.computerscience.entity.User;
import com.example.computerscience.entity.UserNotificationSettings;
import com.example.computerscience.repository.UserNotificationSettingsRepository;
import com.example.computerscience.repository.UserRepository;
import com.example.computerscience.service.UserNotificationSettingsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

/**
 * 用户通知设置服务实现类
 */
@Service
public class UserNotificationSettingsServiceImpl implements UserNotificationSettingsService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserNotificationSettingsServiceImpl.class);
    
    @Autowired
    private UserNotificationSettingsRepository settingsRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    @Transactional
    public UserNotificationSettings getOrCreateSettings(Long userId) {
        Optional<UserNotificationSettings> settingsOpt = settingsRepository.findByUserId(userId);
        if (settingsOpt.isPresent()) {
            return settingsOpt.get();
        }
        
        // 创建默认设置
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            logger.warn("用户不存在: {}", userId);
            return null;
        }
        
        UserNotificationSettings settings = new UserNotificationSettings();
        settings.setUser(userOpt.get());
        // 所有通知默认开启
        settings.setSystemNotificationEnabled(true);
        settings.setLearningReminderEnabled(true);
        settings.setQaReplyEnabled(true);
        settings.setCommentReplyEnabled(true);
        settings.setCommentLikeEnabled(true);
        settings.setCommentDeleteEnabled(true);
        settings.setResourceCommentEnabled(true);
        
        return settingsRepository.save(settings);
    }
    
    @Override
    @Transactional
    public UserNotificationSettings updateSettings(Long userId, Map<String, Boolean> settings) {
        UserNotificationSettings userSettings = getOrCreateSettings(userId);
        if (userSettings == null) {
            return null;
        }
        
        if (settings.containsKey("systemNotificationEnabled")) {
            userSettings.setSystemNotificationEnabled(settings.get("systemNotificationEnabled"));
        }
        if (settings.containsKey("learningReminderEnabled")) {
            userSettings.setLearningReminderEnabled(settings.get("learningReminderEnabled"));
        }
        if (settings.containsKey("qaReplyEnabled")) {
            userSettings.setQaReplyEnabled(settings.get("qaReplyEnabled"));
        }
        if (settings.containsKey("commentReplyEnabled")) {
            userSettings.setCommentReplyEnabled(settings.get("commentReplyEnabled"));
        }
        if (settings.containsKey("commentLikeEnabled")) {
            userSettings.setCommentLikeEnabled(settings.get("commentLikeEnabled"));
        }
        if (settings.containsKey("commentDeleteEnabled")) {
            userSettings.setCommentDeleteEnabled(settings.get("commentDeleteEnabled"));
        }
        if (settings.containsKey("resourceCommentEnabled")) {
            userSettings.setResourceCommentEnabled(settings.get("resourceCommentEnabled"));
        }
        
        return settingsRepository.save(userSettings);
    }
    
    @Override
    public boolean isNotificationEnabled(Long userId, NotificationType type) {
        UserNotificationSettings settings = getOrCreateSettings(userId);
        if (settings == null) {
            return true; // 默认开启
        }
        return settings.isNotificationEnabled(type);
    }
    
    @Override
    public UserNotificationSettings getSettings(Long userId) {
        return getOrCreateSettings(userId);
    }
}

