package com.example.computerscience.repository;

import com.example.computerscience.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志Repository
 */
@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {
    
    /**
     * 根据用户ID查找操作日志
     */
    Page<OperationLog> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据操作类型查找日志
     */
    Page<OperationLog> findByOperationType(String operationType, Pageable pageable);
    
    /**
     * 根据模块查找日志
     */
    Page<OperationLog> findByModule(String module, Pageable pageable);
    
    /**
     * 根据状态查找日志
     */
    Page<OperationLog> findByStatus(String status, Pageable pageable);
    
    /**
     * 根据时间范围查找日志
     */
    @Query("SELECT o FROM OperationLog o WHERE o.operationTime BETWEEN :startTime AND :endTime ORDER BY o.operationTime DESC")
    Page<OperationLog> findByOperationTimeBetween(@Param("startTime") LocalDateTime startTime,
                                                   @Param("endTime") LocalDateTime endTime,
                                                   Pageable pageable);
    
    /**
     * 根据用户ID和时间范围查找日志
     */
    @Query("SELECT o FROM OperationLog o WHERE o.userId = :userId AND o.operationTime BETWEEN :startTime AND :endTime ORDER BY o.operationTime DESC")
    Page<OperationLog> findByUserIdAndOperationTimeBetween(@Param("userId") Long userId,
                                                            @Param("startTime") LocalDateTime startTime,
                                                            @Param("endTime") LocalDateTime endTime,
                                                            Pageable pageable);
    
    /**
     * 根据模块和时间范围查找日志
     */
    @Query("SELECT o FROM OperationLog o WHERE o.module = :module AND o.operationTime BETWEEN :startTime AND :endTime ORDER BY o.operationTime DESC")
    Page<OperationLog> findByModuleAndOperationTimeBetween(@Param("module") String module,
                                                            @Param("startTime") LocalDateTime startTime,
                                                            @Param("endTime") LocalDateTime endTime,
                                                            Pageable pageable);
    
    /**
     * 统计指定时间范围内的操作次数
     */
    @Query("SELECT COUNT(o) FROM OperationLog o WHERE o.operationTime BETWEEN :startTime AND :endTime")
    Long countByOperationTimeBetween(@Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找最近的操作日志
     */
    List<OperationLog> findTop10ByOrderByOperationTimeDesc();
}

