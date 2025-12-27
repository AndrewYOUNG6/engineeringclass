package com.example.computerscience.service;

import com.example.computerscience.entity.PermissionEntity;
import com.example.computerscience.entity.Role;
import com.example.computerscience.log.LogUtils;
import com.example.computerscience.repository.PermissionRepository;
import com.example.computerscience.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色服务层
 * 处理角色和权限相关的业务逻辑
 */
@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    private static final Logger logger = LogUtils.getLogger(RoleService.class);

    /**
     * 获取所有角色（包含权限信息）
     */
    public List<Role> getAllRoles() {
        List<Role> roles = roleRepository.findAll();
        // 确保权限被加载（因为使用了LAZY加载）
        for (Role role : roles) {
            // 触发懒加载
            role.getPermissions().size();
        }
        return roles;
    }

    /**
     * 获取所有可注册的角色（非默认角色或默认角色）
     */
    public List<Role> getRegisterableRoles() {
        return roleRepository.findAll();
    }

    /**
     * 根据ID获取角色
     */
    public Optional<Role> getRoleById(Long id) {
        return roleRepository.findById(id);
    }

    /**
     * 根据代码获取角色
     */
    public Optional<Role> getRoleByCode(String code) {
        return roleRepository.findByCode(code);
    }

    /**
     * 创建新角色
     */
    @Transactional
    public Role createRole(String name, String code, String description, Set<Long> permissionIds) {
        // 检查角色代码是否已存在
        if (roleRepository.existsByCode(code)) {
            throw new RuntimeException("角色代码已存在: " + code);
        }

        // 检查角色名称是否已存在
        if (roleRepository.existsByName(name)) {
            throw new RuntimeException("角色名称已存在: " + name);
        }

        Role role = new Role();
        role.setName(name);
        role.setCode(code);
        role.setDescription(description);
        role.setIsDefault(false);

        // 分配权限
        if (permissionIds != null && !permissionIds.isEmpty()) {
            Set<PermissionEntity> permissions = new HashSet<>();
            for (Long permissionId : permissionIds) {
                Optional<PermissionEntity> permission = permissionRepository.findById(permissionId);
                if (permission.isPresent()) {
                    permissions.add(permission.get());
                } else {
                    logger.warn("权限不存在: {}", permissionId);
                }
            }
            role.setPermissions(permissions);
        }

        Role savedRole = roleRepository.save(role);
        logger.info("创建角色成功: {}", savedRole.getCode());
        return savedRole;
    }

    /**
     * 更新角色
     */
    @Transactional
    public Role updateRole(Long id, String name, String description, Set<Long> permissionIds) {
        Optional<Role> roleOpt = roleRepository.findById(id);
        if (!roleOpt.isPresent()) {
            throw new RuntimeException("角色不存在: " + id);
        }

        Role role = roleOpt.get();

        // 如果是默认角色，不允许修改代码和名称
        if (role.getIsDefault()) {
            logger.warn("尝试修改默认角色: {}", role.getCode());
            // 只允许修改描述和权限
        } else {
            // 检查名称是否与其他角色冲突
            if (name != null && !name.equals(role.getName())) {
                Optional<Role> existingRole = roleRepository.findByName(name);
                if (existingRole.isPresent() && !existingRole.get().getId().equals(id)) {
                    throw new RuntimeException("角色名称已存在: " + name);
                }
                role.setName(name);
            }
        }

        if (description != null) {
            role.setDescription(description);
        }

        // 更新权限
        if (permissionIds != null) {
            Set<PermissionEntity> permissions = new HashSet<>();
            for (Long permissionId : permissionIds) {
                Optional<PermissionEntity> permission = permissionRepository.findById(permissionId);
                if (permission.isPresent()) {
                    permissions.add(permission.get());
                }
            }
            role.setPermissions(permissions);
        }

        Role updatedRole = roleRepository.save(role);
        logger.info("更新角色成功: {}", updatedRole.getCode());
        return updatedRole;
    }

    /**
     * 删除角色
     */
    @Transactional
    public void deleteRole(Long id) {
        Optional<Role> roleOpt = roleRepository.findById(id);
        if (!roleOpt.isPresent()) {
            throw new RuntimeException("角色不存在: " + id);
        }

        Role role = roleOpt.get();
        if (role.getIsDefault()) {
            throw new RuntimeException("不能删除默认角色: " + role.getCode());
        }

        roleRepository.deleteById(id);
        logger.info("删除角色成功: {}", role.getCode());
    }

    /**
     * 为角色分配权限
     */
    @Transactional
    public Role assignPermissions(Long roleId, Set<Long> permissionIds) {
        Optional<Role> roleOpt = roleRepository.findById(roleId);
        if (!roleOpt.isPresent()) {
            throw new RuntimeException("角色不存在: " + roleId);
        }

        Role role = roleOpt.get();
        Set<PermissionEntity> permissions = new HashSet<>();
        for (Long permissionId : permissionIds) {
            Optional<PermissionEntity> permission = permissionRepository.findById(permissionId);
            if (permission.isPresent()) {
                permissions.add(permission.get());
            }
        }
        role.setPermissions(permissions);

        Role updatedRole = roleRepository.save(role);
        logger.info("为角色分配权限成功: {}", updatedRole.getCode());
        return updatedRole;
    }

    /**
     * 检查角色是否有任何管理权限
     * @param roleCode 角色代码
     * @return 如果有任何权限返回true，否则返回false
     */
    public boolean hasAnyPermission(String roleCode) {
        Optional<Role> roleOpt = roleRepository.findByCode(roleCode);
        if (!roleOpt.isPresent()) {
            return false;
        }
        Role role = roleOpt.get();
        // 强制触发懒加载：调用 size() 会触发数据库查询
        Set<PermissionEntity> permissions = role.getPermissions();
        if (permissions != null) {
            int count = permissions.size(); // 触发懒加载
            return count > 0;
        }
        return false;
    }

    /**
     * 根据角色代码获取权限列表
     * @param roleCode 角色代码
     * @return 权限代码集合
     */
    public Set<String> getPermissionCodesByRoleCode(String roleCode) {
        Optional<Role> roleOpt = roleRepository.findByCode(roleCode);
        if (!roleOpt.isPresent()) {
            return new HashSet<>();
        }
        Role role = roleOpt.get();
        Set<PermissionEntity> permissions = role.getPermissions();
        return permissions.stream()
                .map(PermissionEntity::getCode)
                .collect(Collectors.toSet());
    }
}

