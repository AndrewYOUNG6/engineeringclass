package com.example.computerscience.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Redis缓存服务类 - 临时禁用模式
 * 提供统一的缓存操作接口
 */
@Service
public class CacheService {

    private static final Logger logger = LoggerFactory.getLogger(CacheService.class);

    // private RedisTemplate<String, Object> redisTemplate;

    public void set(String key, Object value) {
        // No-op
    }

    public void set(String key, Object value, long timeout) {
        // No-op
    }

    public Object get(String key) {
        return null;
    }

    public void delete(String key) {
        // No-op
    }

    public boolean hasKey(String key) {
        return false;
    }

    public void setUserCache(Long userId, Object user) {
        // No-op
    }

    public Object getUserCache(Long userId) {
        return null;
    }

    public void deleteUserCache(Long userId) {
        // No-op
    }

    public void setResourceCache(Long resourceId, Object resource) {
        // No-op
    }

    public Object getResourceCache(Long resourceId) {
        return null;
    }

    public void deleteResourceCache(Long resourceId) {
        // No-op
    }

    public void setLearningPathCache(Long pathId, Object path) {
        // No-op
    }

    public Object getLearningPathCache(Long pathId) {
        return null;
    }

    public void deleteLearningPathCache(Long pathId) {
        // No-op
    }

    public void setAuthCache(String token, Object user) {
        // No-op
    }

    public Object getAuthCache(String token) {
        return null;
    }

    public void deleteAuthCache(String token) {
        // No-op
    }

    public void clearAllCache() {
        // No-op
    }

    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("status", "disabled");
        return stats;
    }
}