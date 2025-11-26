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
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/api/**")  // 拦截所有/api开头的请求
                .excludePathPatterns("/api/auth/login")  // 排除登录接口
                .excludePathPatterns("/api/auth/register")  // 排除注册接口
                .excludePathPatterns("/api/auth/forgot-password")  // 排除忘记密码接口
                .excludePathPatterns("/api/mock/login") // 排除模拟登录接口
                .excludePathPatterns("/api/upload/**"); // 排除文件上传接口
    }
}