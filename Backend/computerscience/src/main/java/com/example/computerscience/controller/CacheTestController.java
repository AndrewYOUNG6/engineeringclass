package com.example.computerscience.controller;

import com.example.computerscience.service.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 缓存测试控制器
 * 用于测试Redis连接和缓存功能
 */
@RestController
@RequestMapping("/api/cache")
public class CacheTestController {

    @Autowired
    private CacheService cacheService;

    /**
     * 测试缓存设置和获取
     */
    @GetMapping("/test")
    public Map<String, Object> testCache() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 测试设置缓存
            String testKey = "test_key_" + System.currentTimeMillis();
            String testValue = "Hello Redis! " + System.currentTimeMillis();
            
            cacheService.set(testKey, testValue, 60); // 60秒过期
            
            // 测试获取缓存
            Object cachedValue = cacheService.get(testKey);
            
            // 测试结果
            result.put("success", true);
            result.put("testKey", testKey);
            result.put("testValue", testValue);
            result.put("cachedValue", cachedValue);
            result.put("cacheHit", testValue.equals(cachedValue));
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
        }
        
        return result;
    }

    /**
     * 获取缓存统计信息
     */
    @GetMapping("/stats")
    public Map<String, Object> getCacheStats() {
        try {
            return cacheService.getCacheStats();
        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", e.getMessage());
            errorResult.put("errorType", e.getClass().getSimpleName());
            return errorResult;
        }
    }

    /**
     * 清空所有缓存
     */
    @GetMapping("/clear")
    public Map<String, Object> clearCache() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            cacheService.clearAllCache();
            result.put("success", true);
            result.put("message", "所有缓存已清空");
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
        }
        
        return result;
    }

    /**
     * 测试用户缓存
     */
    @GetMapping("/test-user")
    public Map<String, Object> testUserCache() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Long testUserId = 999L;
            String testUserName = "测试用户" + System.currentTimeMillis();
            
            // 创建测试用户数据
            Map<String, Object> testUser = new HashMap<>();
            testUser.put("id", testUserId);
            testUser.put("name", testUserName);
            testUser.put("email", "test@example.com");
            
            // 设置用户缓存
            cacheService.setUserCache(testUserId, testUser);
            
            // 获取用户缓存
            Object cachedUser = cacheService.getUserCache(testUserId);
            
            // 测试结果
            result.put("success", true);
            result.put("testUser", testUser);
            result.put("cachedUser", cachedUser);
            result.put("cacheHit", testUser.equals(cachedUser));
            
            // 清理测试数据
            cacheService.deleteUserCache(testUserId);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
        }
        
        return result;
    }

    /**
     * 测试资源缓存
     */
    @GetMapping("/test-resource")
    public Map<String, Object> testResourceCache() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Long testResourceId = 999L;
            String testResourceTitle = "测试资源" + System.currentTimeMillis();
            
            // 创建测试资源数据
            Map<String, Object> testResource = new HashMap<>();
            testResource.put("id", testResourceId);
            testResource.put("title", testResourceTitle);
            testResource.put("type", "video");
            
            // 设置资源缓存
            cacheService.setResourceCache(testResourceId, testResource);
            
            // 获取资源缓存
            Object cachedResource = cacheService.getResourceCache(testResourceId);
            
            // 测试结果
            result.put("success", true);
            result.put("testResource", testResource);
            result.put("cachedResource", cachedResource);
            result.put("cacheHit", testResource.equals(cachedResource));
            
            // 清理测试数据
            cacheService.deleteResourceCache(testResourceId);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
        }
        
        return result;
    }
}