package com.example.computerscience.filter;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * XSS过滤器
 * 拦截所有请求，将HttpServletRequest包装为XssHttpServletRequestWrapper
 */
@Component
@Order(1) // 优先级最高
@WebFilter(filterName = "xssFilter", urlPatterns = "/*")
public class XssFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        // 排除掉不需要过滤的路径（如果有）
        // 这里对所有请求进行过滤
        chain.doFilter(new XssHttpServletRequestWrapper(req), response);
    }

    @Override
    public void destroy() {
    }
}
