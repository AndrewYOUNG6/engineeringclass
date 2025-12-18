package com.example.computerscience.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Redis缓存服务类
 * 提供统一的缓存操作接口
 */
@Service
public class CacheService {

    private static final Logger logger = LoggerFactory.getLogger(CacheService.class);

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;
    
    // 初始化时记录Redis状态
    {
        if (redisTemplate == null) {
            logger.warn("========== CacheService初始化: RedisTemplate未注入 ==========");
        } else {
            logger.info("========== CacheService初始化: RedisTemplate已注入 ==========");
        }
    }

    // 检查Redis是否可用
    private boolean isRedisAvailable() {
        if (redisTemplate == null) {
            return false;
        }
        try {
            // 尝试ping Redis连接
            RedisConnectionFactory factory = redisTemplate.getConnectionFactory();
            if (factory != null) {
                RedisConnection connection = factory.getConnection();
                if (connection != null) {
                    connection.ping();
                    connection.close();
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            logger.warn("Redis连接检查失败: {}", e.getMessage());
            return false;
        }
    }

    public void set(String key, Object value) {
        if (isRedisAvailable()) {
            try {
                redisTemplate.opsForValue().set(key, value);
            } catch (Exception e) {
                logger.warn("Redis set操作失败: key={}, error={}", key, e.getMessage());
            }
        }
    }

    public void set(String key, Object value, long timeout) {
        if (isRedisAvailable()) {
            try {
                redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
                logger.info("========== Redis缓存已设置: key={}, timeout={}秒 ==========", key, timeout);
            } catch (Exception e) {
                logger.warn("Redis set操作失败: key={}, error={}", key, e.getMessage());
            }
        } else {
            logger.warn("Redis不可用，无法设置缓存: key={}", key);
        }
    }

    public Object get(String key) {
        if (isRedisAvailable()) {
            try {
                Object value = redisTemplate.opsForValue().get(key);
                if (value != null) {
                    logger.info("========== Redis缓存命中: key={} ==========", key);
                }
                return value;
            } catch (Exception e) {
                logger.warn("Redis get操作失败: key={}, error={}", key, e.getMessage());
                return null;
            }
        }
        return null;
    }

    public void delete(String key) {
        if (isRedisAvailable()) {
            try {
                redisTemplate.delete(key);
            } catch (Exception e) {
                logger.warn("Redis delete操作失败: key={}, error={}", key, e.getMessage());
            }
        }
    }

    public boolean hasKey(String key) {
        if (isRedisAvailable()) {
            try {
                Boolean result = redisTemplate.hasKey(key);
                return Boolean.TRUE.equals(result);
            } catch (Exception e) {
                logger.warn("Redis hasKey操作失败: key={}, error={}", key, e.getMessage());
                return false;
            }
        }
        return false;
    }

    public void setUserCache(Long userId, Object user) {
        set("user:" + userId, user, 1800); // 30分钟过期
    }

    public Object getUserCache(Long userId) {
        return get("user:" + userId);
    }

    public void deleteUserCache(Long userId) {
        delete("user:" + userId);
    }

    public void setResourceCache(Long resourceId, Object resource) {
        set("resource:" + resourceId, resource, 3600); // 1小时过期
    }

    public Object getResourceCache(Long resourceId) {
        return get("resource:" + resourceId);
    }

    public void deleteResourceCache(Long resourceId) {
        delete("resource:" + resourceId);
    }

    // 热门资源缓存
    public void setPopularResourcesCache(Object resources) {
        set("popular_resources", resources, 1800); // 30分钟过期
    }

    public Object getPopularResourcesCache() {
        return get("popular_resources");
    }

    public void deletePopularResourcesCache() {
        delete("popular_resources");
    }

    // 热门标签缓存
    public void setPopularTagsCache(Object tags) {
        set("popular_tags", tags, 1800); // 30分钟过期
    }

    public Object getPopularTagsCache() {
        return get("popular_tags");
    }

    public void deletePopularTagsCache() {
        delete("popular_tags");
    }

    public void setLearningPathCache(Long pathId, Object path) {
        set("learning_path:" + pathId, path, 3600);
    }

    public Object getLearningPathCache(Long pathId) {
        return get("learning_path:" + pathId);
    }

    public void deleteLearningPathCache(Long pathId) {
        delete("learning_path:" + pathId);
    }

    public void setAuthCache(String token, Object user) {
        set("auth:" + token, user, 86400); // 24小时过期
    }

    public Object getAuthCache(String token) {
        return get("auth:" + token);
    }

    public void deleteAuthCache(String token) {
        delete("auth:" + token);
    }

    public void clearAllCache() {
        if (isRedisAvailable()) {
            try {
                RedisConnectionFactory factory = redisTemplate.getConnectionFactory();
                if (factory != null) {
                    factory.getConnection().flushDb();
                    logger.info("已清除所有Redis缓存");
                }
            } catch (Exception e) {
                logger.error("清除Redis缓存失败: error={}", e.getMessage(), e);
            }
        }
    }

    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        if (isRedisAvailable()) {
            try {
                stats.put("status", "enabled");
                stats.put("connection", "connected");
            } catch (Exception e) {
                stats.put("status", "error");
                stats.put("error", e.getMessage());
            }
        } else {
            stats.put("status", "disabled");
        }
        return stats;
    }
}