package com.example.computerscience.log;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 日志工具类
 * 封装SLF4J日志框架的常用操作
 */
public class LogUtils {
    
    /**
     * 获取Logger实例
     */
    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }

    /**
     * 记录Debug级别日志
     */
    public static void debug(Logger logger, String message) {
        if (logger.isDebugEnabled()) {
            logger.debug(message);
        }
    }

    /**
     * 记录Debug级别日志（带参数）
     */
    public static void debug(Logger logger, String message, Object... args) {
        if (logger.isDebugEnabled()) {
            logger.debug(message, args);
        }
    }

    /**
     * 记录Info级别日志
     */
    public static void info(Logger logger, String message) {
        if (logger.isInfoEnabled()) {
            logger.info(message);
        }
    }

    /**
     * 记录Info级别日志（带参数）
     */
    public static void info(Logger logger, String message, Object... args) {
        if (logger.isInfoEnabled()) {
            logger.info(message, args);
        }
    }

    /**
     * 记录Warn级别日志
     */
    public static void warn(Logger logger, String message) {
        if (logger.isWarnEnabled()) {
            logger.warn(message);
        }
    }

    /**
     * 记录Warn级别日志（带异常）
     */
    public static void warn(Logger logger, String message, Throwable throwable) {
        if (logger.isWarnEnabled()) {
            logger.warn(message, throwable);
        }
    }

    /**
     * 记录Error级别日志
     */
    public static void error(Logger logger, String message) {
        if (logger.isErrorEnabled()) {
            logger.error(message);
        }
    }

    /**
     * 记录Error级别日志（带异常）
     */
    public static void error(Logger logger, String message, Throwable throwable) {
        if (logger.isErrorEnabled()) {
            logger.error(message, throwable);
        }
    }

    /**
     * 记录Warn级别日志（带参数）
     */
    public static void warn(Logger logger, String message, Object... args) {
        if (logger.isWarnEnabled()) {
            logger.warn(message, args);
        }
    }

    /**
     * 记录Error级别日志（带参数）
     */
    public static void error(Logger logger, String message, Object... args) {
        if (logger.isErrorEnabled()) {
            logger.error(message, args);
        }
    }

    /**
     * 记录方法调用开始日志
     */
    public static void methodStart(Logger logger, String methodName) {
        debug(logger, "方法[{}]开始执行", methodName);
    }

    /**
     * 记录方法调用结束日志
     */
    public static void methodEnd(Logger logger, String methodName) {
        debug(logger, "方法[{}]执行结束", methodName);
    }

    /**
     * 记录方法调用耗时日志
     */
    public static void methodTime(Logger logger, String methodName, long startTimeMillis) {
        long duration = System.currentTimeMillis() - startTimeMillis;
        info(logger, "方法[{}]执行耗时: {}ms", methodName, duration);
    }
}

/**DEBUG - 方法[createUser]开始执行
INFO  - 开始创建用户: john_doe
WARN  - 创建用户失败: 用户名已存在
INFO  - 方法[createUser]执行耗时: 45ms
DEBUG - 方法[createUser]执行结束 */

/**
 * public class UserService {
    private static final Logger logger = LogUtils.getLogger(UserService.class);
    
    public User createUser(User user) {
        // 记录方法开始
        LogUtils.methodStart(logger, "createUser");
        long startTime = System.currentTimeMillis();
        
        try {
            LogUtils.info(logger, "开始创建用户: {}", user.getUsername());
            
            // 业务逻辑
            validateUser(user);
            User savedUser = userRepository.save(user);
            
            LogUtils.info(logger, "用户创建成功, ID: {}", savedUser.getId());
            return savedUser;
            
        } catch (BusinessException e) {
            LogUtils.warn(logger, "创建用户失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            LogUtils.error(logger, "创建用户时发生系统错误", e);
            throw new BusinessException("SYSTEM_ERROR", "系统错误");
        } finally {
            // 记录方法耗时
            LogUtils.methodTime(logger, "createUser", startTime);
            LogUtils.methodEnd(logger, "createUser");
        }
    }
}
 */