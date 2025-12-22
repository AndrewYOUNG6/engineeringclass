package com.example.computerscience.aspect;

import com.example.computerscience.annotation.LogOperation;
import com.example.computerscience.entity.User;
import com.example.computerscience.service.OperationLogService;
import com.example.computerscience.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 操作日志切面
 * 使用AOP自动记录操作日志
 */
@Aspect
@Component
public class OperationLogAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(OperationLogAspect.class);
    
    @Autowired
    private OperationLogService operationLogService;
    
    @Autowired
    private UserService userService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 定义切点：所有标注了@LogOperation注解的方法
     */
    @Pointcut("@annotation(com.example.computerscience.annotation.LogOperation)")
    public void logOperationPointcut() {}
    
    /**
     * 环绕通知：记录操作日志
     */
    @Around("logOperationPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String status = "SUCCESS";
        String errorMessage = null;
        Object result = null;
        
        try {
            // 执行目标方法
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            status = "FAILED";
            errorMessage = e.getMessage();
            throw e;
        } finally {
            try {
                // 记录操作日志
                recordOperationLog(joinPoint, startTime, status, errorMessage);
            } catch (Exception e) {
                // 记录日志失败不应该影响业务逻辑
                logger.error("记录操作日志失败", e);
            }
        }
    }
    
    /**
     * 记录操作日志
     */
    private void recordOperationLog(ProceedingJoinPoint joinPoint, long startTime, 
                                    String status, String errorMessage) {
        try {
            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }
            
            HttpServletRequest request = attributes.getRequest();
            
            // 获取方法签名和注解信息
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            LogOperation logOperation = method.getAnnotation(LogOperation.class);
            
            if (logOperation == null) {
                return;
            }
            
            // 获取用户信息（从请求头中获取）
            Long userId = getUserIdFromRequest(request);
            String username = getUsernameFromRequest(request);
            
            // 获取请求参数
            String requestParams = getRequestParams(joinPoint, request);
            
            // 计算执行时间
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 获取模块名称，如果为空则从类名推断
            String module = logOperation.module();
            if (module == null || module.isEmpty()) {
                module = extractModuleFromClassName(joinPoint.getTarget().getClass().getSimpleName());
            }
            
            // 获取操作描述，如果为空则使用方法名
            String description = logOperation.description();
            if (description == null || description.isEmpty()) {
                description = method.getName();
            }
            
            // 增强操作描述，添加上下文信息（如问题ID、资源ID等）
            description = enhanceDescription(description, request, joinPoint);
            
            // 记录日志
            operationLogService.logOperation(
                userId,
                username,
                logOperation.operationType(),
                module,
                description,
                request.getMethod(),
                request.getRequestURI(),
                requestParams,
                getClientIpAddress(request),
                request.getHeader("User-Agent"),
                status,
                errorMessage,
                executionTime
            );
        } catch (Exception e) {
            logger.error("记录操作日志异常", e);
        }
    }
    
    /**
     * 从请求中获取用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        try {
            String userIdStr = request.getHeader("X-User-Id");
            if (userIdStr != null && !userIdStr.isEmpty()) {
                return Long.parseLong(userIdStr);
            }
        } catch (Exception e) {
            logger.debug("获取用户ID失败", e);
        }
        return null;
    }
    
    /**
     * 从请求中获取用户名
     */
    private String getUsernameFromRequest(HttpServletRequest request) {
        // 首先尝试从请求头获取
        String username = request.getHeader("X-Username");
        if (username != null && !username.isEmpty()) {
            return username;
        }
        
        // 如果请求头中没有，尝试从用户ID查询
        Long userId = getUserIdFromRequest(request);
        if (userId != null) {
            try {
                Optional<User> userOpt = userService.findById(userId);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    return user.getName() != null ? user.getName() : 
                           (user.getUsername() != null ? user.getUsername() : null);
                }
            } catch (Exception e) {
                logger.debug("从用户ID查询用户名失败", e);
            }
        }
        
        return null;
    }
    
    /**
     * 获取请求参数
     */
    private String getRequestParams(ProceedingJoinPoint joinPoint, HttpServletRequest request) {
        try {
            Map<String, Object> params = new HashMap<>();
            
            // 获取方法参数
            Object[] args = joinPoint.getArgs();
            String[] paramNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
            
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                // 跳过HttpServletRequest和HttpServletResponse等对象
                if (arg instanceof HttpServletRequest || 
                    arg instanceof javax.servlet.http.HttpServletResponse) {
                    continue;
                }
                // 只记录简单类型和字符串，避免记录大对象
                if (arg == null || 
                    arg instanceof String || 
                    arg instanceof Number || 
                    arg instanceof Boolean) {
                    params.put(paramNames[i], arg);
                }
            }
            
            // 获取查询参数
            Map<String, String[]> parameterMap = request.getParameterMap();
            for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                String[] values = entry.getValue();
                if (values != null && values.length > 0) {
                    params.put(entry.getKey(), values.length == 1 ? values[0] : values);
                }
            }
            
            return objectMapper.writeValueAsString(params);
        } catch (Exception e) {
            logger.debug("获取请求参数失败", e);
            return "{}";
        }
    }
    
    /**
     * 从类名提取模块名称
     */
    private String extractModuleFromClassName(String className) {
        if (className.endsWith("Controller")) {
            return className.substring(0, className.length() - 10).toUpperCase();
        }
        return className.toUpperCase();
    }
    
    /**
     * 增强操作描述，添加上下文信息（如问题ID、资源ID等）
     */
    private String enhanceDescription(String description, HttpServletRequest request, ProceedingJoinPoint joinPoint) {
        try {
            String uri = request.getRequestURI();
            String enhancedDesc = description;
            
            // 从URL路径中提取ID
            if (uri.contains("/questions/")) {
                // 提取问题ID
                String[] parts = uri.split("/questions/");
                if (parts.length > 1) {
                    String idPart = parts[1].split("/")[0];
                    if (idPart.matches("\\d+")) {
                        enhancedDesc = description + " (问题ID: " + idPart + ")";
                    }
                }
            } else if (uri.contains("/resources/") && !uri.contains("/recommended")) {
                // 提取资源ID
                String[] parts = uri.split("/resources/");
                if (parts.length > 1) {
                    String idPart = parts[1].split("/")[0];
                    if (idPart.matches("\\d+")) {
                        enhancedDesc = description + " (资源ID: " + idPart + ")";
                    }
                }
            } else if (uri.contains("/sessions/")) {
                // 提取会话ID（考试会话）
                String[] parts = uri.split("/sessions/");
                if (parts.length > 1) {
                    String idPart = parts[1].split("/")[0];
                    if (idPart.matches("\\d+")) {
                        if (uri.contains("/submit")) {
                            enhancedDesc = description + " (会话ID: " + idPart + ")";
                        }
                    }
                }
            } else if (uri.contains("/answers") && request.getMethod().equals("POST")) {
                // 从请求参数中提取问题ID（回答问题时）
                try {
                    Object[] args = joinPoint.getArgs();
                    for (Object arg : args) {
                        if (arg != null && arg.getClass().getSimpleName().contains("Request")) {
                            // 尝试通过反射获取questionId字段
                            try {
                                java.lang.reflect.Field field = arg.getClass().getDeclaredField("questionId");
                                field.setAccessible(true);
                                Object questionId = field.get(arg);
                                if (questionId != null) {
                                    enhancedDesc = description + " (问题ID: " + questionId + ")";
                                    break;
                                }
                            } catch (Exception e) {
                                // 忽略反射异常
                            }
                        }
                    }
                } catch (Exception e) {
                    // 忽略异常
                }
            } else if (uri.contains("/sessions") && request.getMethod().equals("POST") && !uri.contains("/sessions/")) {
                // 从请求参数中提取试卷ID（开始考试时）
                try {
                    Object[] args = joinPoint.getArgs();
                    for (Object arg : args) {
                        if (arg instanceof Map) {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> map = (Map<String, Object>) arg;
                            Object paperId = map.get("paperId");
                            if (paperId != null) {
                                enhancedDesc = description + " (试卷ID: " + paperId + ")";
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    // 忽略异常
                }
            }
            
            return enhancedDesc;
        } catch (Exception e) {
            logger.debug("增强操作描述失败", e);
            return description;
        }
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}

