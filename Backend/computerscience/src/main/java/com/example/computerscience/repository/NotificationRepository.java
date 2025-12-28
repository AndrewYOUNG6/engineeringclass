package com.example.computerscience.repository;

import com.example.computerscience.entity.Notification;
import com.example.computerscience.entity.NotificationType;
import com.example.computerscience.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 通知Repository
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    /**
     * 根据用户查找通知（分页）
     */
    Page<Notification> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    /**
     * 根据用户和是否已读查找通知（分页）
     */
    Page<Notification> findByUserAndIsReadOrderByCreatedAtDesc(User user, Boolean isRead, Pageable pageable);
    
    /**
     * 查找用户未读通知（分页，明确处理NULL值）
     * 虽然数据库已有NOT NULL约束，但为了健壮性保留此方法
     */
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND (n.isRead = false OR n.isRead IS NULL) ORDER BY n.createdAt DESC")
    Page<Notification> findUnreadByUserOrderByCreatedAtDesc(@Param("user") User user, Pageable pageable);
    
    /**
     * 根据用户和通知类型查找通知（分页）
     */
    Page<Notification> findByUserAndTypeOrderByCreatedAtDesc(User user, NotificationType type, Pageable pageable);
    
    /**
     * 统计用户未读通知数量
     * 使用自定义查询确保正确处理NULL值（虽然数据库已有NOT NULL约束，但为了健壮性）
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user = :user AND (n.isRead = false OR n.isRead IS NULL)")
    long countByUserAndIsReadFalse(@Param("user") User user);
    
    /**
     * 统计用户指定类型的未读通知数量
     * 使用自定义查询确保正确处理NULL值
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user = :user AND n.type = :type AND (n.isRead = false OR n.isRead IS NULL)")
    long countByUserAndTypeAndIsReadFalse(@Param("user") User user, @Param("type") NotificationType type);
    
    /**
     * 标记指定通知为已读
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.id = :id AND n.user.id = :userId")
    int markAsRead(@Param("id") Long id, @Param("userId") Long userId);
    
    /**
     * 批量标记用户的所有通知为已读
     * 明确处理NULL值（虽然数据库已有NOT NULL约束）
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user.id = :userId AND (n.isRead = false OR n.isRead IS NULL)")
    int markAllAsRead(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和类型批量标记为已读
     * 明确处理NULL值
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user.id = :userId AND n.type = :type AND (n.isRead = false OR n.isRead IS NULL)")
    int markAllAsReadByType(@Param("userId") Long userId, @Param("type") NotificationType type);
    
    /**
     * 删除用户的所有已读通知
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.user.id = :userId AND n.isRead = true")
    int deleteReadNotifications(@Param("userId") Long userId);
    
    /**
     * 根据关联ID和类型查找通知
     */
    List<Notification> findByRelatedIdAndRelatedTypeAndType(Long relatedId, String relatedType, NotificationType type);
    
    /**
     * 根据关联ID、关联类型和通知类型批量删除通知（用于删除系统公告时级联删除用户通知）
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.relatedId = :relatedId AND n.relatedType = :relatedType AND n.type = :type")
    int deleteByRelatedIdAndRelatedTypeAndType(@Param("relatedId") Long relatedId, 
                                                @Param("relatedType") String relatedType,
                                                @Param("type") NotificationType type);
    
    /**
     * 使用原生SQL查询用户通知（容错处理无效枚举值）
     */
    @Query(value = "SELECT * FROM notifications WHERE user_id = :userId ORDER BY created_at DESC", 
           nativeQuery = true)
    List<Object[]> findUserNotificationsNative(@Param("userId") Long userId);
    
    /**
     * 统计用户通知总数（原生查询）
     */
    @Query(value = "SELECT COUNT(*) FROM notifications WHERE user_id = :userId", 
           nativeQuery = true)
    long countUserNotificationsNative(@Param("userId") Long userId);
    
    /**
     * 使用原生SQL查询用户未读通知（容错处理无效枚举值）
     */
    @Query(value = "SELECT * FROM notifications WHERE user_id = :userId AND (is_read = false OR is_read IS NULL) ORDER BY created_at DESC", 
           nativeQuery = true)
    List<Object[]> findUnreadUserNotificationsNative(@Param("userId") Long userId);
    
    /**
     * 统计用户未读通知数量（原生查询）
     */
    @Query(value = "SELECT COUNT(*) FROM notifications WHERE user_id = :userId AND (is_read = false OR is_read IS NULL)", 
           nativeQuery = true)
    long countUnreadUserNotificationsNative(@Param("userId") Long userId);
}

