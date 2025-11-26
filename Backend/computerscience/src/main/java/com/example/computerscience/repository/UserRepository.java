package com.example.computerscience.repository;

import com.example.computerscience.entity.User;
import com.example.computerscience.entity.UserRole;
import com.example.computerscience.entity.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问层
 * 继承JpaRepository获得基本的CRUD操作
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);
    
    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据邮箱或用户名查找用户
     */
    Optional<User> findByEmailOrUsername(String email, String username);
    
    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 根据状态查找用户
     */
    List<User> findByStatus(UserStatus status);
    
    /**
     * 根据状态查找用户（分页）
     */
    Page<User> findByStatus(UserStatus status, Pageable pageable);
    
    /**
     * 根据角色查找用户
     */
    List<User> findByRole(UserRole role);
    
    /**
     * 根据角色查找用户（分页）
     */
    Page<User> findByRole(UserRole role, Pageable pageable);
    
    /**
     * 根据角色和状态查找用户
     */
    List<User> findByRoleAndStatus(UserRole role, UserStatus status);
    
    /**
     * 查找最近登录的用户
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginTime > :since ORDER BY u.lastLoginTime DESC")
    List<User> findRecentlyActiveUsers(@Param("since") LocalDateTime since);
    
    /**
     * 查找指定时间段内创建的用户
     */
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    List<User> findUsersByCreatedDateRange(@Param("startDate") LocalDateTime startDate, 
                                          @Param("endDate") LocalDateTime endDate);
    
    /**
     * 更新用户最后登录时间
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginTime = :loginTime WHERE u.id = :userId")
    void updateLastLoginTime(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);
    
    /**
     * 更新用户状态
     */
    @Modifying
    @Query("UPDATE User u SET u.status = :status WHERE u.id = :userId")
    void updateUserStatus(@Param("userId") Long userId, @Param("status") UserStatus status);
    
    /**
     * 统计用户数量
     */
    long count();
    
    /**
     * 统计指定状态的用户数量
     */
    long countByStatus(UserStatus status);
    
    /**
     * 统计指定角色的用户数量
     */
    long countByRole(UserRole role);
    
    /**
     * 分页查询用户
     */
    Page<User> findAll(Pageable pageable);
    
    /**
     * 根据用户名模糊查询
     */
    List<User> findByUsernameContainingOrNameContainingOrEmailContaining(String username, String name, String email);
    
    /**
     * 根据用户名或邮箱模糊查询（分页）
     */
    Page<User> findByUsernameContainingOrEmailContaining(String username, String email, Pageable pageable);

    /**
     * 获取最近注册的用户
     */
    List<User> findTop5ByOrderByCreatedAtDesc();
    
    /**
     * 查找需要更新密码的用户（超过90天未修改密码）
     */
    @Query("SELECT u FROM User u WHERE u.updatedAt < :expiryDate")
    List<User> findUsersWithExpiredPasswords(@Param("expiryDate") LocalDateTime expiryDate);
}