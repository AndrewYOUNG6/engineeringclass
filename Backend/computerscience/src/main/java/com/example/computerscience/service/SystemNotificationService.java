package com.example.computerscience.service;

import com.example.computerscience.entity.SystemNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

/**
 * 系统通知服务接口
 */
public interface SystemNotificationService {
    
    /**
     * 发布系统通知（公告）
     * 发送给所有开启系统通知的用户（包括教师和学生）
     * @param adminId 管理员ID
     * @param title 通知标题
     * @param content 通知内容
     * @return 系统通知记录
     */
    SystemNotification publishNotification(Long adminId, String title, String content);
    
    /**
     * 删除系统通知（公告）
     * 同时删除所有用户接收到的该通知
     * @param notificationId 系统通知ID
     * @return 是否删除成功
     */
    boolean deleteAnnouncement(Long notificationId);
    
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

