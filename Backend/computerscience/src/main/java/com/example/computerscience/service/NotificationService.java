package com.example.computerscience.service;

import com.example.computerscience.entity.Notification;
import com.example.computerscience.entity.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

/**
 * 通知服务接口
 */
public interface NotificationService {
    
    /**
     * 创建通知
     */
    Notification createNotification(Long userId, NotificationType type, String title, String content, 
                                   Long relatedId, String relatedType);
    
    /**
     * 创建通知（带资源ID）
     */
    Notification createNotification(Long userId, NotificationType type, String title, String content, 
                                   Long relatedId, String relatedType, Long resourceId);
    
    /**
     * 批量创建通知
     */
    int batchCreateNotifications(List<Long> userIds, NotificationType type, String title, String content,
                                 Long relatedId, String relatedType);
    
    /**
     * 批量创建通知（优化版本：批量插入，不检查用户设置，假设传入的userIds都是需要通知的用户）
     * 用于学习提醒等场景，在调用此方法前已通过Repository查询过滤出开启通知的用户
     */
    int batchCreateNotificationsOptimized(List<Long> userIds, NotificationType type, String title, String content,
                                          Long relatedId, String relatedType, Long resourceId);
    
    /**
     * 获取用户通知列表（分页）
     */
    Page<Map<String, Object>> getUserNotifications(Long userId, Pageable pageable);
    
    /**
     * 获取用户未读通知列表（分页）
     */
    Page<Map<String, Object>> getUnreadNotifications(Long userId, Pageable pageable);
    
    /**
     * 获取用户指定类型的通知列表（分页）
     */
    Page<Map<String, Object>> getNotificationsByType(Long userId, NotificationType type, Pageable pageable);
    
    /**
     * 获取未读通知数量
     */
    long getUnreadCount(Long userId);
    
    /**
     * 标记通知为已读
     */
    boolean markAsRead(Long notificationId, Long userId);
    
    /**
     * 标记所有通知为已读
     */
    int markAllAsRead(Long userId);
    
    /**
     * 标记指定类型的所有通知为已读
     */
    int markAllAsReadByType(Long userId, NotificationType type);
    
    /**
     * 删除已读通知
     */
    int deleteReadNotifications(Long userId);
    
    /**
     * 删除指定通知
     */
    boolean deleteNotification(Long notificationId, Long userId);
    
    /**
     * 推送通知到WebSocket（如果用户在线）
     */
    void pushNotificationToUser(Long userId, Notification notification);
}

