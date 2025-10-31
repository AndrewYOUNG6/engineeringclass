package com.example.computerscience.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Redis缓存服务类
 * 提供统一的缓存操作接口
 */
@Service
public class CacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 缓存前缀定义
     */
    private static final String USER_CACHE_PREFIX = "user:";
    private static final String RESOURCE_CACHE_PREFIX = "resource:";
    private static final String LEARNING_PATH_CACHE_PREFIX = "learning_path:";
    private static final String AUTH_CACHE_PREFIX = "auth:";

    /**
     * 默认过期时间（1小时）
     */
    private static final long DEFAULT_EXPIRE_TIME = 3600;

    /**
     * 用户缓存过期时间（30分钟）
     */
    private static final long USER_EXPIRE_TIME = 1800;

    /**
     * 资源缓存过期时间（2小时）
     */
    private static final long RESOURCE_EXPIRE_TIME = 7200;

    /**
     * 学习路径缓存过期时间（4小时）
     */
    private static final long LEARNING_PATH_EXPIRE_TIME = 14400;

    /**
     * 认证缓存过期时间（24小时）
     */
    private static final long AUTH_EXPIRE_TIME = 86400;

    /**
     * 设置缓存
     *
     * @param key   缓存键
     * @param value 缓存值
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value, DEFAULT_EXPIRE_TIME, java.util.concurrent.TimeUnit.SECONDS);
    }

    /**
     * 设置缓存并指定过期时间
     *
     * @param key     缓存键
     * @param value   缓存值
     * @param timeout 过期时间（秒）
     */
    public void set(String key, Object value, long timeout) {
        redisTemplate.opsForValue().set(key, value, timeout, java.util.concurrent.TimeUnit.SECONDS);
    }

    /**
     * 获取缓存
     *
     * @param key 缓存键
     * @return 缓存值
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除缓存
     *
     * @param key 缓存键
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    /**
     * 判断缓存是否存在
     *
     * @param key 缓存键
     * @return 是否存在
     */
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * 设置用户缓存
     *
     * @param userId 用户ID
     * @param user   用户对象
     */
    public void setUserCache(Long userId, Object user) {
        String key = USER_CACHE_PREFIX + userId;
        set(key, user, USER_EXPIRE_TIME);
    }

    /**
     * 获取用户缓存
     *
     * @param userId 用户ID
     * @return 用户对象
     */
    public Object getUserCache(Long userId) {
        String key = USER_CACHE_PREFIX + userId;
        return get(key);
    }

    /**
     * 删除用户缓存
     *
     * @param userId 用户ID
     */
    public void deleteUserCache(Long userId) {
        String key = USER_CACHE_PREFIX + userId;
        delete(key);
    }

    /**
     * 设置资源缓存
     *
     * @param resourceId 资源ID
     * @param resource   资源对象
     */
    public void setResourceCache(Long resourceId, Object resource) {
        String key = RESOURCE_CACHE_PREFIX + resourceId;
        set(key, resource, RESOURCE_EXPIRE_TIME);
    }

    /**
     * 获取资源缓存
     *
     * @param resourceId 资源ID
     * @return 资源对象
     */
    public Object getResourceCache(Long resourceId) {
        String key = RESOURCE_CACHE_PREFIX + resourceId;
        return get(key);
    }

    /**
     * 删除资源缓存
     *
     * @param resourceId 资源ID
     */
    public void deleteResourceCache(Long resourceId) {
        String key = RESOURCE_CACHE_PREFIX + resourceId;
        delete(key);
    }

    /**
     * 设置学习路径缓存
     *
     * @param pathId 学习路径ID
     * @param path   学习路径对象
     */
    public void setLearningPathCache(Long pathId, Object path) {
        String key = LEARNING_PATH_CACHE_PREFIX + pathId;
        set(key, path, LEARNING_PATH_EXPIRE_TIME);
    }

    /**
     * 获取学习路径缓存
     *
     * @param pathId 学习路径ID
     * @return 学习路径对象
     */
    public Object getLearningPathCache(Long pathId) {
        String key = LEARNING_PATH_CACHE_PREFIX + pathId;
        return get(key);
    }

    /**
     * 删除学习路径缓存
     *
     * @param pathId 学习路径ID
     */
    public void deleteLearningPathCache(Long pathId) {
        String key = LEARNING_PATH_CACHE_PREFIX + pathId;
        delete(key);
    }

    /**
     * 设置认证缓存
     *
     * @param token 认证token
     * @param user  用户对象
     */
    public void setAuthCache(String token, Object user) {
        String key = AUTH_CACHE_PREFIX + token;
        set(key, user, AUTH_EXPIRE_TIME);
    }

    /**
     * 获取认证缓存
     *
     * @param token 认证token
     * @return 用户对象
     */
    public Object getAuthCache(String token) {
        String key = AUTH_CACHE_PREFIX + token;
        return get(key);
    }

    /**
     * 删除认证缓存
     *
     * @param token 认证token
     */
    public void deleteAuthCache(String token) {
        String key = AUTH_CACHE_PREFIX + token;
        delete(key);
    }

    /**
     * 清空所有缓存
     */
    public void clearAllCache() {
        // 获取所有缓存键
        Set<String> keys = redisTemplate.keys("*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    /**
     * 获取缓存统计信息
     *
     * @return 统计信息
     */
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取数据库大小
        Long dbSize = redisTemplate.execute((org.springframework.data.redis.core.RedisCallback<Long>) connection -> connection.dbSize());
        stats.put("dbSize", dbSize);
        
        // 获取内存信息（需要Redis支持INFO命令）
        try {
            Properties info = redisTemplate.execute((org.springframework.data.redis.core.RedisCallback<Properties>) connection -> {
                return connection.info();
            });
            if (info != null) {
                stats.put("memoryUsed", info.getProperty("used_memory_human"));
                stats.put("memoryPeak", info.getProperty("used_memory_peak_human"));
            }
        } catch (Exception e) {
            stats.put("memoryError", "无法获取内存信息");
        }
        
        return stats;
    }
}