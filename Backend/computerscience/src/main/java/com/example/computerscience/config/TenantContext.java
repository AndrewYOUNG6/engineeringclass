package com.example.computerscience.config;

/**
 * 租户上下文
 * 用于管理当前线程的租户信息
 */
public class TenantContext {
    
    private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();
    
    /**
     * 设置当前租户
     */
    public static void setCurrentTenant(String tenantId) {
        currentTenant.set(tenantId);
    }
    
    /**
     * 获取当前租户
     */
    public static String getCurrentTenant() {
        return currentTenant.get();
    }
    
    /**
     * 清除当前租户
     */
    public static void clear() {
        currentTenant.remove();
    }
}