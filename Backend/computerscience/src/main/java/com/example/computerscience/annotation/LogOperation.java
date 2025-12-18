package com.example.computerscience.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 用于标记需要记录操作日志的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LogOperation {
    
    /**
     * 操作类型，如：CREATE, UPDATE, DELETE, QUERY等
     */
    String operationType() default "QUERY";
    
    /**
     * 模块名称，如：USER, RESOURCE, QUESTION等
     */
    String module() default "";
    
    /**
     * 操作描述
     */
    String description() default "";
}

