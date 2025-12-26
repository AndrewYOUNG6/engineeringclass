package com.example.computerscience.repository;

import com.example.computerscience.entity.User;
import com.example.computerscience.entity.UserNotificationSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
}

