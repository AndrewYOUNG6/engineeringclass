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