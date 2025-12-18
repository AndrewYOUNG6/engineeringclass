package com.example.computerscience.controller;

import com.example.computerscience.entity.LoginLog;
import com.example.computerscience.entity.OperationLog;
import com.example.computerscience.service.LoginLogService;
import com.example.computerscience.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 日志管理控制器
 * 提供日志查询接口，供管理员使用
 */
@RestController
@RequestMapping("/api/admin/logs")
public class LogController {
    
    @Autowired
    private LoginLogService loginLogService;
    
    @Autowired
    private OperationLogService operationLogService;
    
    /**
     * 分页查询登录日志
     */
    @GetMapping("/login")
    public ResponseEntity<Map<String, Object>> getLoginLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String ipAddress,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Page<LoginLog> loginLogs;
            
            if (userId != null && startTime != null && endTime != null) {
                loginLogs = loginLogService.getLoginLogsByUserIdAndTimeRange(userId, startTime, endTime, page, size);
            } else if (userId != null) {
                loginLogs = loginLogService.getLoginLogsByUserId(userId, page, size);
            } else if (status != null) {
                loginLogs = loginLogService.getLoginLogsByStatus(status, page, size);
            } else if (ipAddress != null) {
                loginLogs = loginLogService.getLoginLogsByIp(ipAddress, page, size);
            } else if (startTime != null && endTime != null) {
                loginLogs = loginLogService.getLoginLogsByTimeRange(startTime, endTime, page, size);
            } else {
                loginLogs = loginLogService.getLoginLogs(page, size);
            }
            
            response.put("success", true);
            response.put("data", loginLogs.getContent());
            response.put("totalElements", loginLogs.getTotalElements());
            response.put("totalPages", loginLogs.getTotalPages());
            response.put("currentPage", page);
            response.put("pageSize", size);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询登录日志失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 分页查询操作日志
     */
    @GetMapping("/operation")
    public ResponseEntity<Map<String, Object>> getOperationLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Page<OperationLog> operationLogs;
            
            if (userId != null && startTime != null && endTime != null) {
                operationLogs = operationLogService.getOperationLogsByUserIdAndTimeRange(userId, startTime, endTime, page, size);
            } else if (module != null && startTime != null && endTime != null) {
                operationLogs = operationLogService.getOperationLogsByModuleAndTimeRange(module, startTime, endTime, page, size);
            } else if (userId != null) {
                operationLogs = operationLogService.getOperationLogsByUserId(userId, page, size);
            } else if (operationType != null) {
                operationLogs = operationLogService.getOperationLogsByType(operationType, page, size);
            } else if (module != null) {
                operationLogs = operationLogService.getOperationLogsByModule(module, page, size);
            } else if (status != null) {
                operationLogs = operationLogService.getOperationLogsByStatus(status, page, size);
            } else if (startTime != null && endTime != null) {
                operationLogs = operationLogService.getOperationLogsByTimeRange(startTime, endTime, page, size);
            } else {
                operationLogs = operationLogService.getOperationLogs(page, size);
            }
            
            response.put("success", true);
            response.put("data", operationLogs.getContent());
            response.put("totalElements", operationLogs.getTotalElements());
            response.put("totalPages", operationLogs.getTotalPages());
            response.put("currentPage", page);
            response.put("pageSize", size);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询操作日志失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取登录统计信息
     */
    @GetMapping("/login/statistics")
    public ResponseEntity<Map<String, Object>> getLoginStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 如果没有指定时间范围，默认查询最近7天
            if (startTime == null) {
                startTime = LocalDateTime.now().minusDays(7);
            }
            if (endTime == null) {
                endTime = LocalDateTime.now();
            }
            
            Map<String, Object> statistics = loginLogService.getLoginStatistics(startTime, endTime);
            
            response.put("success", true);
            response.put("data", statistics);
            response.put("startTime", startTime);
            response.put("endTime", endTime);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取登录统计失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}

