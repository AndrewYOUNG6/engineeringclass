package com.example.computerscience.service;

import com.example.computerscience.entity.LoginLog;
import com.example.computerscience.repository.LoginLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录日志服务类
 */
@Service
public class LoginLogService {
    
    @Autowired
    private LoginLogRepository loginLogRepository;
    
    /**
     * 保存登录日志
     */
    @Transactional
    public LoginLog saveLoginLog(LoginLog loginLog) {
        return loginLogRepository.save(loginLog);
    }
    
    /**
     * 记录登录成功日志
     */
    @Transactional
    public void logLoginSuccess(Long userId, String username, String email, 
                                String ipAddress, String userAgent) {
        LoginLog loginLog = new LoginLog(userId, username, email, ipAddress, 
                                        userAgent, "SUCCESS", null);
        loginLogRepository.save(loginLog);
    }
    
    /**
     * 记录登录失败日志
     */
    @Transactional
    public void logLoginFailure(String email, String ipAddress, String userAgent, 
                                String failureReason) {
        LoginLog loginLog = new LoginLog(null, null, email, ipAddress, 
                                        userAgent, "FAILED", failureReason);
        loginLogRepository.save(loginLog);
    }
    
    /**
     * 分页查询登录日志
     */
    public Page<LoginLog> getLoginLogs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "loginTime"));
        return loginLogRepository.findAll(pageable);
    }
    
    /**
     * 根据用户ID分页查询登录日志
     */
    public Page<LoginLog> getLoginLogsByUserId(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "loginTime"));
        return loginLogRepository.findByUserId(userId, pageable);
    }
    
    /**
     * 根据登录状态分页查询
     */
    public Page<LoginLog> getLoginLogsByStatus(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "loginTime"));
        return loginLogRepository.findByLoginStatus(status, pageable);
    }
    
    /**
     * 根据IP地址分页查询
     */
    public Page<LoginLog> getLoginLogsByIp(String ipAddress, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "loginTime"));
        return loginLogRepository.findByIpAddress(ipAddress, pageable);
    }
    
    /**
     * 根据时间范围分页查询
     */
    public Page<LoginLog> getLoginLogsByTimeRange(LocalDateTime startTime, 
                                                   LocalDateTime endTime, 
                                                   int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "loginTime"));
        return loginLogRepository.findByLoginTimeBetween(startTime, endTime, pageable);
    }
    
    /**
     * 根据用户ID和时间范围分页查询
     */
    public Page<LoginLog> getLoginLogsByUserIdAndTimeRange(Long userId,
                                                            LocalDateTime startTime,
                                                            LocalDateTime endTime,
                                                            int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "loginTime"));
        return loginLogRepository.findByUserIdAndLoginTimeBetween(userId, startTime, endTime, pageable);
    }
    
    /**
     * 获取登录统计信息
     */
    public Map<String, Object> getLoginStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalLogins", loginLogRepository.countByLoginTimeBetween(startTime, endTime));
        stats.put("successLogins", loginLogRepository.countSuccessByLoginTimeBetween(startTime, endTime));
        stats.put("failedLogins", loginLogRepository.countFailedByLoginTimeBetween(startTime, endTime));
        return stats;
    }
    
    /**
     * 获取所有登录日志（用于导出，支持筛选条件）
     */
    public List<LoginLog> getAllLoginLogsForExport(Long userId, String status, 
                                                    LocalDateTime startTime, LocalDateTime endTime) {
        if (userId != null && startTime != null && endTime != null) {
            return loginLogRepository.findByUserIdAndLoginTimeBetween(userId, startTime, endTime, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "loginTime"))).getContent();
        } else if (userId != null) {
            return loginLogRepository.findByUserId(userId, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "loginTime"))).getContent();
        } else if (status != null) {
            return loginLogRepository.findByLoginStatus(status, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "loginTime"))).getContent();
        } else if (startTime != null && endTime != null) {
            return loginLogRepository.findByLoginTimeBetween(startTime, endTime, 
                    PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "loginTime"))).getContent();
        } else {
            return loginLogRepository.findAll(Sort.by(Sort.Direction.DESC, "loginTime"));
        }
    }
}

