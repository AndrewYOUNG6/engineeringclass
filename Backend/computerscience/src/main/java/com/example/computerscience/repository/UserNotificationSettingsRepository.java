package com.example.computerscience.repository;

import com.example.computerscience.entity.User;
import com.example.computerscience.entity.UserNotificationSettings;
import com.example.computerscience.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户通知设置Repository
 */
@Repository
public interface UserNotificationSettingsRepository extends JpaRepository<UserNotificationSettings, Long> {
    
    /**
     * 根据用户查找通知设置
     */
    Optional<UserNotificationSettings> findByUser(User user);
    
    /**
     * 根据用户ID查找通知设置
     * 使用 @Query 注解，因为实体类中使用 @OneToOne 关联，字段名是 user 而不是 userId
     */
    @Query("SELECT s FROM UserNotificationSettings s WHERE s.user.id = :userId")
    Optional<UserNotificationSettings> findByUserId(@Param("userId") Long userId);
    
    /**
     * 检查用户是否存在通知设置
     * 使用 @Query 注解，因为实体类中使用 @OneToOne 关联，字段名是 user 而不是 userId
     */
    @Query("SELECT COUNT(s) > 0 FROM UserNotificationSettings s WHERE s.user.id = :userId")
    boolean existsByUserId(@Param("userId") Long userId);
    
    /**
     * 批量查询开启学习提醒的学生用户ID
     * 在数据库层面过滤，只返回开启学习提醒且角色为学生的用户ID
     */
    @Query("SELECT s.user.id FROM UserNotificationSettings s " +
           "WHERE s.user.id IN :userIds " +
           "AND s.user.role = :role " +
           "AND s.learningReminderEnabled = true")
    List<Long> findEnabledStudentIdsForLearningReminder(
            @Param("userIds") List<Long> userIds,
            @Param("role") UserRole role);
    
    /**
     * 批量查询开启系统通知的用户ID
     * 在数据库层面过滤，只返回开启系统通知的用户ID（包括教师和学生）
     */
    @Query("SELECT s.user.id FROM UserNotificationSettings s " +
           "WHERE s.user.id IN :userIds " +
           "AND s.systemNotificationEnabled = true")
    List<Long> findEnabledUserIdsForSystemNotification(@Param("userIds") List<Long> userIds);
}

