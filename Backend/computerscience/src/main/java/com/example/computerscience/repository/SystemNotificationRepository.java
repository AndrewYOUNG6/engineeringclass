package com.example.computerscience.repository;

import com.example.computerscience.entity.SystemNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 系统通知发布记录Repository
 */
@Repository
public interface SystemNotificationRepository extends JpaRepository<SystemNotification, Long> {
    
    /**
     * 根据管理员ID查找系统通知（分页）
     */
    Page<SystemNotification> findByAdminIdOrderByCreatedAtDesc(Long adminId, Pageable pageable);
    
    /**
     * 查找所有系统通知（分页，按创建时间倒序）
     */
    Page<SystemNotification> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * 根据目标类型查找系统通知
     */
    List<SystemNotification> findByTargetType(SystemNotification.TargetType targetType);
}

