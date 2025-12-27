package com.example.computerscience.repository;

import com.example.computerscience.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 权限Repository接口
 */
@Repository
public interface PermissionRepository extends JpaRepository<PermissionEntity, Long> {
    
    /**
     * 根据权限代码查找权限
     */
    Optional<PermissionEntity> findByCode(String code);
    
    /**
     * 根据权限名称查找权限
     */
    Optional<PermissionEntity> findByName(String name);
    
    /**
     * 检查权限代码是否存在
     */
    boolean existsByCode(String code);
}

