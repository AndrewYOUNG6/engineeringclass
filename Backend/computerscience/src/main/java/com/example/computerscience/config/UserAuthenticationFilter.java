package com.example.computerscience.config;

import com.example.computerscience.entity.User;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/**
 * 用户认证过滤器
 * 从请求头中获取用户ID，查询用户信息并设置到SecurityContext
 */
@Component
public class UserAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private UserService userService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, 
                                     @NonNull HttpServletResponse response, 
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {
        // 从请求头获取用户ID
        String userIdStr = request.getHeader("X-User-Id");
        
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                Long userId = Long.parseLong(userIdStr);
                User user = userService.findById(userId).orElse(null);
                
                if (user != null) {
                    // 创建认证对象
                    String roleName = "ROLE_" + user.getRole().name();
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority(roleName);
                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                        user, 
                        null, 
                        Collections.singletonList(authority)
                    );
                    
                    // 设置到SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception e) {
                // 忽略错误，继续执行
                logger.debug("Failed to parse user ID from header: " + userIdStr, e);
            }
        }
        
        filterChain.doFilter(request, response);
    }
}

