package com.example.computerscience.repository;

import com.example.computerscience.entity.LoginLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 登录日志Repository
 */
@Repository
public interface LoginLogRepository extends JpaRepository<LoginLog, Long> {
    
    /**
     * 根据用户ID查找登录日志
     */
    Page<LoginLog> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据登录状态查找日志
     */
    Page<LoginLog> findByLoginStatus(String loginStatus, Pageable pageable);
    
    /**
     * 根据IP地址查找日志
     */
    Page<LoginLog> findByIpAddress(String ipAddress, Pageable pageable);
    
    /**
     * 根据时间范围查找日志
     */
    @Query("SELECT l FROM LoginLog l WHERE l.loginTime BETWEEN :startTime AND :endTime ORDER BY l.loginTime DESC")
    Page<LoginLog> findByLoginTimeBetween(@Param("startTime") LocalDateTime startTime, 
                                          @Param("endTime") LocalDateTime endTime, 
                                          Pageable pageable);
    
    /**
     * 根据用户ID和时间范围查找日志
     */
    @Query("SELECT l FROM LoginLog l WHERE l.userId = :userId AND l.loginTime BETWEEN :startTime AND :endTime ORDER BY l.loginTime DESC")
    Page<LoginLog> findByUserIdAndLoginTimeBetween(@Param("userId") Long userId,
                                                    @Param("startTime") LocalDateTime startTime,
                                                    @Param("endTime") LocalDateTime endTime,
                                                    Pageable pageable);
    
    /**
     * 统计指定时间范围内的登录次数
     */
    @Query("SELECT COUNT(l) FROM LoginLog l WHERE l.loginTime BETWEEN :startTime AND :endTime")
    Long countByLoginTimeBetween(@Param("startTime") LocalDateTime startTime, 
                                 @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计指定时间范围内的成功登录次数
     */
    @Query("SELECT COUNT(l) FROM LoginLog l WHERE l.loginStatus = 'SUCCESS' AND l.loginTime BETWEEN :startTime AND :endTime")
    Long countSuccessByLoginTimeBetween(@Param("startTime") LocalDateTime startTime, 
                                       @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计指定时间范围内的失败登录次数
     */
    @Query("SELECT COUNT(l) FROM LoginLog l WHERE l.loginStatus = 'FAILED' AND l.loginTime BETWEEN :startTime AND :endTime")
    Long countFailedByLoginTimeBetween(@Param("startTime") LocalDateTime startTime, 
                                      @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找最近的登录日志
     */
    List<LoginLog> findTop10ByOrderByLoginTimeDesc();
}

