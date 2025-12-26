package com.example.computerscience.service;

import com.example.computerscience.entity.SystemNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

/**
 * 系统通知服务接口
 */
public interface SystemNotificationService {
    
    /**
     * 发布系统通知
     * @param adminId 管理员ID
     * @param title 通知标题
     * @param content 通知内容
     * @param targetType 目标类型
     * @param targetUserIds 目标用户ID列表（当targetType为SPECIFIC_USER时使用）
     * @return 系统通知记录
     */
    SystemNotification publishNotification(Long adminId, String title, String content,
                                          SystemNotification.TargetType targetType, List<Long> targetUserIds);
    
    /**
     * 获取系统通知发布记录（分页）
     */
    Page<SystemNotification> getSystemNotifications(Pageable pageable);
    
    /**
     * 根据管理员ID获取系统通知发布记录（分页）
     */
    Page<SystemNotification> getSystemNotificationsByAdmin(Long adminId, Pageable pageable);
    
    /**
     * 获取系统通知统计信息
     */
    Map<String, Object> getNotificationStats(Long notificationId);
}

