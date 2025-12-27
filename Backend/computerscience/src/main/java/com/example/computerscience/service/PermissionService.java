package com.example.computerscience.service;

import com.example.computerscience.entity.PermissionEntity;
import com.example.computerscience.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 权限服务层
 * 处理权限相关的业务逻辑
 */
@Service
public class PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

    /**
     * 获取所有权限
     */
    public List<PermissionEntity> getAllPermissions() {
        return permissionRepository.findAll();
    }

    /**
     * 根据ID获取权限
     */
    public Optional<PermissionEntity> getPermissionById(Long id) {
        return permissionRepository.findById(id);
    }

    /**
     * 根据代码获取权限
     */
    public Optional<PermissionEntity> getPermissionByCode(String code) {
        return permissionRepository.findByCode(code);
    }
}

