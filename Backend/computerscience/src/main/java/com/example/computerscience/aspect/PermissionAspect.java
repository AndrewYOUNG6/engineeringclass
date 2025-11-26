package com.example.computerscience.aspect;

import com.example.computerscience.annotation.RequiresPermission;
import com.example.computerscience.entity.User;
import com.example.computerscience.service.RbacService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * 权限验证切面
 * 处理@RequiresPermission注解的权限验证逻辑
 */
@Aspect
// @Component // 暂时禁用，避免与PermissionInterceptor冲突
public class PermissionAspect {

    @Autowired
    private RbacService rbacService;

    /**
     * 定义切入点：所有带有@RequiresPermission注解的方法
     */
    @Pointcut("@annotation(com.example.computerscience.annotation.RequiresPermission)")
    public void requiresPermissionPointcut() {
    }

    /**
     * 环绕通知：执行权限验证
     */
    @Around("requiresPermissionPointcut()")
    public Object checkPermission(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return createErrorResponse("用户未认证");
        }

        // 获取当前用户
        User currentUser = null;
        if (authentication.getPrincipal() instanceof User) {
            currentUser = (User) authentication.getPrincipal();
        }

        if (currentUser == null) {
            return createErrorResponse("无法获取用户信息");
        }

        // 获取方法上的@RequiresPermission注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresPermission requiresPermission = method.getAnnotation(RequiresPermission.class);

        if (requiresPermission == null) {
            return createErrorResponse("权限配置错误");
        }

        String resource = requiresPermission.resource();
        String action = requiresPermission.action();

        // 验证权限
        boolean hasPermission = rbacService.hasPermission(currentUser.getId(), resource, action);

        if (!hasPermission) {
            return createErrorResponse("没有权限访问该资源");
        }

        // 有权限，继续执行原方法
        return joinPoint.proceed();
    }

    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}