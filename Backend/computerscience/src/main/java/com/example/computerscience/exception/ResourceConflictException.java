package com.example.computerscience.exception;

/**
 * 资源冲突异常
 * 当尝试创建已存在的资源时抛出此异常（如重复邮箱、用户名等）
 * 对应HTTP 409 Conflict状态码
 */
public class ResourceConflictException extends RuntimeException {
    
    private final String resourceType;
    private final String resourceValue;
    
    public ResourceConflictException(String message) {
        super(message);
        this.resourceType = null;
        this.resourceValue = null;
    }
    
    public ResourceConflictException(String message, String resourceType, String resourceValue) {
        super(message);
        this.resourceType = resourceType;
        this.resourceValue = resourceValue;
    }
    
    public String getResourceType() {
        return resourceType;
    }
    
    public String getResourceValue() {
        return resourceValue;
    }
}

