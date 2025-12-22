package com.example.computerscience.service;

import com.example.computerscience.entity.OperationLog;
import com.example.computerscience.repository.OperationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 操作日志服务类
 */
@Service
public class OperationLogService {
    
    @Autowired
    private OperationLogRepository operationLogRepository;
    
    /**
     * 保存操作日志（异步执行，提高性能）
     */
    @Async
    @Transactional
    public void saveOperationLog(OperationLog operationLog) {
        operationLogRepository.save(operationLog);
    }
    
    /**
     * 记录操作日志
     */
    @Async
    @Transactional
    public void logOperation(Long userId, String username, String operationType, 
                            String module, String operationDesc, String requestMethod,
                            String requestUrl, String requestParams, String ipAddress,
                            String userAgent, String status, String errorMessage, 
                            Long executionTime) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperationType(operationType);
        log.setModule(module);
        log.setOperationDesc(operationDesc);
        log.setRequestMethod(requestMethod);
        log.setRequestUrl(requestUrl);
        log.setRequestParams(requestParams);
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setStatus(status);
        log.setErrorMessage(errorMessage);
        log.setExecutionTime(executionTime);
        log.setOperationTime(LocalDateTime.now());
        
        operationLogRepository.save(log);
    }
    
    /**
     * 分页查询操作日志
     */
    public Page<OperationLog> getOperationLogs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "operationTime"));
        return operationLogRepository.findAll(pageable);
    }
    
    /**
     * 根据用户ID分页查询操作日志
     */
    public Page<OperationLog> getOperationLogsByUserId(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "operationTime"));
        return operationLogRepository.findByUserId(userId, pageable);
    }
    
    /**
     * 根据操作类型分页查询
     */
    public Page<OperationLog> getOperationLogsByType(String operationType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "operationTime"));
        return operationLogRepository.findByOperationType(operationType, pageable);
    }
    
    /**
     * 根据模块分页查询
     */
    public Page<OperationLog> getOperationLogsByModule(String module, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "operationTime"));
        return operationLogRepository.findByModule(module, pageable);
    }
    
    /**
     * 根据状态分页查询
     */
    public Page<OperationLog> getOperationLogsByStatus(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "operationTime"));
        return operationLogRepository.findByStatus(status, pageable);
    }
    
    /**
     * 根据时间范围分页查询
     */
    public Page<OperationLog> getOperationLogsByTimeRange(LocalDateTime startTime,
                                                           LocalDateTime endTime,
                                                           int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "operationTime"));
        return operationLogRepository.findByOperationTimeBetween(startTime, endTime, pageable);
    }
    
    /**
     * 根据用户ID和时间范围分页查询
     */
    public Page<OperationLog> getOperationLogsByUserIdAndTimeRange(Long userId,
                                                                    LocalDateTime startTime,
                                                                    LocalDateTime endTime,
                                                                    int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "operationTime"));
        return operationLogRepository.findByUserIdAndOperationTimeBetween(userId, startTime, endTime, pageable);
    }
    
    /**
     * 根据模块和时间范围分页查询
     */
    public Page<OperationLog> getOperationLogsByModuleAndTimeRange(String module,
                                                                    LocalDateTime startTime,
                                                                    LocalDateTime endTime,
                                                                    int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "operationTime"));
        return operationLogRepository.findByModuleAndOperationTimeBetween(module, startTime, endTime, pageable);
    }
    
    /**
     * 获取所有操作日志（用于导出，支持筛选条件）
     */
    public List<OperationLog> getAllOperationLogsForExport(Long userId, String operationType, 
                                                            String module, String status,
                                                            LocalDateTime startTime, LocalDateTime endTime) {
        if (userId != null && startTime != null && endTime != null) {
            return operationLogRepository.findByUserIdAndOperationTimeBetween(userId, startTime, endTime, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "operationTime"))).getContent();
        } else if (module != null && startTime != null && endTime != null) {
            return operationLogRepository.findByModuleAndOperationTimeBetween(module, startTime, endTime, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "operationTime"))).getContent();
        } else if (userId != null) {
            return operationLogRepository.findByUserId(userId, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "operationTime"))).getContent();
        } else if (operationType != null) {
            return operationLogRepository.findByOperationType(operationType, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "operationTime"))).getContent();
        } else if (module != null) {
            return operationLogRepository.findByModule(module, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "operationTime"))).getContent();
        } else if (status != null) {
            return operationLogRepository.findByStatus(status, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "operationTime"))).getContent();
        } else if (startTime != null && endTime != null) {
            return operationLogRepository.findByOperationTimeBetween(startTime, endTime, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "operationTime"))).getContent();
        } else {
            return operationLogRepository.findAll(Sort.by(Sort.Direction.DESC, "operationTime"));
        }
    }
}

