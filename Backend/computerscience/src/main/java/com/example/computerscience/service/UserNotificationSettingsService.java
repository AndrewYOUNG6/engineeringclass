package com.example.computerscience.service;

import com.example.computerscience.entity.UserNotificationSettings;
import com.example.computerscience.entity.NotificationType;

import java.util.Map;

/**
 * 用户通知设置服务接口
 */
public interface UserNotificationSettingsService {
    
    /**
     * 获取用户通知设置（如果不存在则创建默认设置）
     */
    UserNotificationSettings getOrCreateSettings(Long userId);
    
    /**
     * 更新用户通知设置
     */
    UserNotificationSettings updateSettings(Long userId, Map<String, Boolean> settings);
    
    /**
     * 检查指定类型的通知是否启用
     */
    boolean isNotificationEnabled(Long userId, NotificationType type);
    
    /**
     * 获取用户通知设置
     */
    UserNotificationSettings getSettings(Long userId);
}

