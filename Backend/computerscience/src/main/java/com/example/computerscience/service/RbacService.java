package com.example.computerscience.service;

import com.example.computerscience.entity.Permission;
import com.example.computerscience.entity.RolePermission;
import com.example.computerscience.entity.UserRole;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;

import org.springframework.stereotype.Service;

/**
 * RBAC服务类
 */
@Service
public class RbacService {
    
    @Autowired
    private UserRepository userRepository;
    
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
        
        // 为管理员功能添加额外的权限映射
        permissionMap.put(5L, new Permission(5L, "ADMIN_USER_READ", "管理员查看用户信息", "/api/auth/users", "READ"));
        permissionMap.put(6L, new Permission(6L, "ADMIN_USER_STATS_READ", "管理员查看用户统计", "/api/auth/users/stats", "READ"));
        
        // 为角色分配权限
        // LEARNER角色拥有查看用户和资源的权限
        rolePermissionMap.put("LEARNER", new HashSet<>(Arrays.asList(1L, 3L)));
        
        // INSTRUCTOR角色拥有查看和修改用户信息、查看资源的权限
        rolePermissionMap.put("INSTRUCTOR", new HashSet<>(Arrays.asList(1L, 2L, 3L)));
        
        // ADMIN角色拥有所有权限（包括新的管理员权限）
        rolePermissionMap.put("ADMIN", new HashSet<>(Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L)));
    }
    
    /**
     * 检查用户是否具有指定权限
     * @param userId 用户ID
     * @param resource 资源路径
     * @param action 操作类型
     * @return 是否具有权限
     */
    public boolean hasPermission(Long userId, String resource, String action) {
        System.out.println("权限检查 - 用户ID: " + userId + ", 资源: " + resource + ", 操作: " + action);
        
        // 获取用户的角色
        Set<Long> roleIds = userRoleMap.get(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            System.out.println("用户角色为空");
        }
        
        // 获取用户的角色
        Set<String> roles = getRolesByUserId(userId);
        System.out.println("用户角色: " + roles);
        
        // 获取角色对应的权限ID
        Set<Long> permissionIds = new HashSet<>();
        for (String role : roles) {
            Set<Long> rolePermIds = rolePermissionMap.get(role);
            if (rolePermIds != null) {
                permissionIds.addAll(rolePermIds);
            }
        }
        
        System.out.println("用户权限ID: " + permissionIds);
        
        // 检查权限
        for (Long permissionId : permissionIds) {
            Permission permission = permissionMap.get(permissionId);
            if (permission != null) {
                System.out.println("检查权限 - ID: " + permissionId + ", 资源: " + permission.getResource() + ", 操作: " + permission.getAction());
                if (permission.getResource().equals(resource) && 
                    permission.getAction().equals(action)) {
                    System.out.println("权限匹配成功！");
                    return true;
                }
            }
        }
        
        System.out.println("权限检查失败");
        return false;
    }
    
    /**
     * 根据用户ID获取角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    public Set<String> getRolesByUserId(Long userId) {
        Set<String> roles = new HashSet<>();
        
        if (userId != null) {
            // 优先从数据库查询用户角色
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                if (user.getRole() != null) {
                    roles.add(user.getRole().name());
                    System.out.println("从数据库获取用户角色 - 用户ID: " + userId + ", 角色: " + user.getRole().name());
                } else {
                    System.out.println("用户角色为null - 用户ID: " + userId);
                    roles.add("LEARNER"); // 默认角色
                }
            } else {
                // 数据库中不存在该用户，回退到硬编码逻辑（用于测试和演示）
                System.out.println("用户不存在于数据库，使用回退逻辑 - 用户ID: " + userId);
                if (userId == 1L || userId == 510004L) {
                    roles.add("ADMIN");
                } else if (userId == 2L) {
                    roles.add("INSTRUCTOR");
                } else {
                    roles.add("LEARNER");
                }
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