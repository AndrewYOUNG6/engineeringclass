package com.example.computerscience.controller;

import com.example.computerscience.entity.PermissionEntity;
import com.example.computerscience.entity.Role;
import com.example.computerscience.log.LogUtils;
import com.example.computerscience.service.PermissionService;
import com.example.computerscience.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色和权限管理控制器
 */
@RestController
@RequestMapping("/api/admin/roles")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;

    private static final Logger logger = LogUtils.getLogger(RoleController.class);

    /**
     * 获取所有角色
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRoles() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Role> roles = roleService.getAllRoles();
            // 转换为包含权限信息的DTO格式（因为Role.permissions使用了@JsonIgnore）
            List<Map<String, Object>> roleList = roles.stream()
                    .map(role -> {
                        Map<String, Object> roleMap = new HashMap<>();
                        roleMap.put("id", role.getId());
                        roleMap.put("name", role.getName());
                        roleMap.put("code", role.getCode());
                        roleMap.put("description", role.getDescription());
                        roleMap.put("isDefault", role.getIsDefault());
                        // 加载并包含权限信息
                        Set<PermissionEntity> permissions = role.getPermissions();
                        List<Map<String, Object>> permissionList = permissions.stream()
                                .map(permission -> {
                                    Map<String, Object> permMap = new HashMap<>();
                                    permMap.put("id", permission.getId());
                                    permMap.put("name", permission.getName());
                                    permMap.put("code", permission.getCode());
                                    permMap.put("description", permission.getDescription());
                                    return permMap;
                                })
                                .collect(Collectors.toList());
                        roleMap.put("permissions", permissionList);
                        return roleMap;
                    })
                    .collect(Collectors.toList());
            response.put("success", true);
            response.put("data", roleList);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取角色列表失败", e);
            response.put("success", false);
            response.put("message", "获取角色列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取所有可注册的角色（用于注册页面）
     */
    @GetMapping("/registerable")
    public ResponseEntity<Map<String, Object>> getRegisterableRoles() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Role> roles = roleService.getRegisterableRoles();
            // 转换为简单的DTO格式
            List<Map<String, Object>> roleList = roles.stream()
                    .map(role -> {
                        Map<String, Object> roleMap = new HashMap<>();
                        roleMap.put("id", role.getId());
                        roleMap.put("name", role.getName());
                        roleMap.put("code", role.getCode());
                        roleMap.put("description", role.getDescription());
                        return roleMap;
                    })
                    .collect(Collectors.toList());
            response.put("success", true);
            response.put("data", roleList);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取可注册角色列表失败", e);
            response.put("success", false);
            response.put("message", "获取角色列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 根据ID获取角色详情（包含权限）
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRoleById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            return roleService.getRoleById(id)
                    .map(role -> {
                        response.put("success", true);
                        response.put("data", role);
                        return ResponseEntity.ok(response);
                    })
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("success", false, "message", "角色不存在")));
        } catch (Exception e) {
            logger.error("获取角色详情失败", e);
            response.put("success", false);
            response.put("message", "获取角色详情失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取所有权限
     */
    @GetMapping("/permissions")
    public ResponseEntity<Map<String, Object>> getAllPermissions() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<PermissionEntity> permissions = permissionService.getAllPermissions();
            response.put("success", true);
            response.put("data", permissions);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取权限列表失败", e);
            response.put("success", false);
            response.put("message", "获取权限列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 创建新角色
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createRole(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String name = (String) request.get("name");
            String code = (String) request.get("code");
            String description = (String) request.get("description");
            
            // 处理权限ID列表（可能是Integer或Long类型）
            Set<Long> permissionIds = null;
            @SuppressWarnings("unchecked")
            List<Object> permissionIdsList = (List<Object>) request.get("permissionIds");
            if (permissionIdsList != null && !permissionIdsList.isEmpty()) {
                permissionIds = permissionIdsList.stream()
                        .map(pid -> {
                            if (pid instanceof Long) {
                                return (Long) pid;
                            } else if (pid instanceof Integer) {
                                return ((Integer) pid).longValue();
                            } else if (pid instanceof Number) {
                                return ((Number) pid).longValue();
                            } else {
                                return Long.parseLong(pid.toString());
                            }
                        })
                        .collect(java.util.stream.Collectors.toSet());
            }

            if (name == null || name.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "角色名称不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (code == null || code.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "角色代码不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            Role role = roleService.createRole(name, code, description, permissionIds);
            response.put("success", true);
            response.put("message", "创建角色成功");
            response.put("data", role);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("创建角色失败", e);
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("创建角色失败", e);
            response.put("success", false);
            response.put("message", "创建角色失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRole(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String name = (String) request.get("name");
            String description = (String) request.get("description");
            
            // 处理权限ID列表（可能是Integer或Long类型）
            Set<Long> permissionIds = null;
            @SuppressWarnings("unchecked")
            List<Object> permissionIdsList = (List<Object>) request.get("permissionIds");
            if (permissionIdsList != null && !permissionIdsList.isEmpty()) {
                permissionIds = permissionIdsList.stream()
                        .map(pid -> {
                            if (pid instanceof Long) {
                                return (Long) pid;
                            } else if (pid instanceof Integer) {
                                return ((Integer) pid).longValue();
                            } else if (pid instanceof Number) {
                                return ((Number) pid).longValue();
                            } else {
                                return Long.parseLong(pid.toString());
                            }
                        })
                        .collect(java.util.stream.Collectors.toSet());
            }

            Role role = roleService.updateRole(id, name, description, permissionIds);
            response.put("success", true);
            response.put("message", "更新角色成功");
            response.put("data", role);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("更新角色失败", e);
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("更新角色失败", e);
            response.put("success", false);
            response.put("message", "更新角色失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRole(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            roleService.deleteRole(id);
            response.put("success", true);
            response.put("message", "删除角色成功");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("删除角色失败", e);
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("删除角色失败", e);
            response.put("success", false);
            response.put("message", "删除角色失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 为角色分配权限
     */
    @PostMapping("/{id}/permissions")
    public ResponseEntity<Map<String, Object>> assignPermissions(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 处理权限ID列表（可能是Integer或Long类型）
            @SuppressWarnings("unchecked")
            List<Object> permissionIdsList = (List<Object>) request.get("permissionIds");
            if (permissionIdsList == null || permissionIdsList.isEmpty()) {
                response.put("success", false);
                response.put("message", "权限ID列表不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            Set<Long> permissionIds = permissionIdsList.stream()
                    .map(pid -> {
                        if (pid instanceof Long) {
                            return (Long) pid;
                        } else if (pid instanceof Integer) {
                            return ((Integer) pid).longValue();
                        } else if (pid instanceof Number) {
                            return ((Number) pid).longValue();
                        } else {
                            return Long.parseLong(pid.toString());
                        }
                    })
                    .collect(java.util.stream.Collectors.toSet());

            Role role = roleService.assignPermissions(id, permissionIds);
            response.put("success", true);
            response.put("message", "分配权限成功");
            response.put("data", role);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("分配权限失败", e);
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("分配权限失败", e);
            response.put("success", false);
            response.put("message", "分配权限失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

