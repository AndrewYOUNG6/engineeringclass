package com.example.computerscience.service;

import com.example.computerscience.entity.Permission;
import com.example.computerscience.entity.RolePermission;
import com.example.computerscience.entity.UserRole;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RBAC服务类
 */
public class RbacService {
    // 模拟数据库存储
    private static final Map<Long, Permission> permissionMap = new ConcurrentHashMap<>();
    private static final Map<String, Set<Long>> rolePermissionMap = new ConcurrentHashMap<>();
    private static final Map<Long, Set<Long>> userRoleMap = new ConcurrentHashMap<>();
    
    // 初始化一些默认权限和角色
    static {
        // 创建一些示例权限
        permissionMap.put(1L, new Permission(1L, "USER_READ", "查看用户信息", "/api/users", "READ"));
        permissionMap.put(2L, new Permission(2L, "USER_WRITE", "修改用户信息", "/api/users", "WRITE"));
        permissionMap.put(3L, new Permission(3L, "RESOURCE_READ", "查看学习资源", "/api/resources", "READ"));
        permissionMap.put(4L, new Permission(4L, "RESOURCE_WRITE", "管理学习资源", "/api/resources", "WRITE"));
        
        // 为角色分配权限
        // LEARNER角色拥有查看用户和资源的权限
        rolePermissionMap.put("LEARNER", new HashSet<>(Arrays.asList(1L, 3L)));
        
        // INSTRUCTOR角色拥有查看和修改用户信息、查看资源的权限
        rolePermissionMap.put("INSTRUCTOR", new HashSet<>(Arrays.asList(1L, 2L, 3L)));
        
        // ADMIN角色拥有所有权限
        rolePermissionMap.put("ADMIN", new HashSet<>(Arrays.asList(1L, 2L, 3L, 4L)));
    }
    
    /**
     * 检查用户是否具有指定权限
     * @param userId 用户ID
     * @param resource 资源路径
     * @param action 操作类型
     * @return 是否具有权限
     */
    public boolean hasPermission(Long userId, String resource, String action) {
        // 获取用户的角色
        Set<Long> roleIds = userRoleMap.get(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return false;
        }
        
        // 获取角色对应的权限ID
        Set<Long> permissionIds = new HashSet<>();
        for (String role : getRolesByUserId(userId)) {
            Set<Long> rolePermIds = rolePermissionMap.get(role);
            if (rolePermIds != null) {
                permissionIds.addAll(rolePermIds);
            }
        }
        
        // 检查权限
        for (Long permissionId : permissionIds) {
            Permission permission = permissionMap.get(permissionId);
            if (permission != null && 
                permission.getResource().equals(resource) && 
                permission.getAction().equals(action)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 根据用户ID获取角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    public Set<String> getRolesByUserId(Long userId) {
        Set<String> roles = new HashSet<>();
        
        // 在实际应用中，这里应该从数据库查询用户的角色
        // 这里为了演示，我们根据用户ID简单映射角色
        if (userId != null) {
            // 模拟用户角色映射
            if (userId == 1L) {
                roles.add("ADMIN");
            } else if (userId == 2L) {
                roles.add("INSTRUCTOR");
            } else {
                roles.add("LEARNER");
            }
        }
        
        return roles;
    }
    
    /**
     * 获取所有权限
     * @return 权限列表
     */
    public List<Permission> getAllPermissions() {
        return new ArrayList<>(permissionMap.values());
    }
    
    /**
     * 根据角色获取权限
     * @param role 角色
     * @return 权限列表
     */
    public List<Permission> getPermissionsByRole(String role) {
        Set<Long> permissionIds = rolePermissionMap.get(role);
        if (permissionIds == null) {
            return new ArrayList<>();
        }
        
        List<Permission> permissions = new ArrayList<>();
        for (Long permissionId : permissionIds) {
            Permission permission = permissionMap.get(permissionId);
            if (permission != null) {
                permissions.add(permission);
            }
        }
        
        return permissions;
    }
    
    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param role 角色
     */
    public void assignRoleToUser(Long userId, String role) {
        userRoleMap.computeIfAbsent(userId, k -> new HashSet<>()).add(getRoleIdByName(role));
    }
    
    /**
     * 根据角色名称获取角色ID
     * @param role 角色名称
     * @return 角色ID
     */
    private Long getRoleIdByName(String role) {
        // 简单映射角色名称到ID
        switch (role) {
            case "LEARNER":
                return 1L;
            case "INSTRUCTOR":
                return 2L;
            case "ADMIN":
                return 3L;
            default:
                return 1L;
        }
    }
}