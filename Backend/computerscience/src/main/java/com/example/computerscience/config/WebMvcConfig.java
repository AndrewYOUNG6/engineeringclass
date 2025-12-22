package com.example.computerscience.config;

import com.example.computerscience.interceptor.PermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebMvc配置类
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Autowired
    private PermissionInterceptor permissionInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册权限拦截器
        // 注意：权限拦截器只检查带有 @RequiresPermission 注解的方法
        // 没有注解的方法会直接放行
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/api/**")  // 拦截所有/api开头的请求
                .excludePathPatterns("/api/auth/**")  // 排除所有认证相关接口
                .excludePathPatterns("/api/mock/login") // 排除模拟登录接口
                .excludePathPatterns("/api/upload/**") // 排除文件上传接口
                .excludePathPatterns("/api/files/**") // 排除文件访问接口
                .excludePathPatterns("/api/resources/**") // 排除所有资源查询接口（包括章节接口）
                .excludePathPatterns("/api/resources/chapters/**") // 明确排除章节接口
                .excludePathPatterns("/actuator/**"); // 排除Actuator端点
    }
}