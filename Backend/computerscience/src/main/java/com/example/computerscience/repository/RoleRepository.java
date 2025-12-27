package com.example.computerscience.repository;

import com.example.computerscience.entity.Role;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 角色Repository接口
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * 根据角色代码查找角色（预加载权限）
     */
    @EntityGraph(attributePaths = "permissions")
    Optional<Role> findByCode(String code);
    
    /**
     * 根据角色名称查找角色
     */
    Optional<Role> findByName(String name);
    
    /**
     * 检查角色代码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 检查角色名称是否存在
     */
    boolean existsByName(String name);
}

