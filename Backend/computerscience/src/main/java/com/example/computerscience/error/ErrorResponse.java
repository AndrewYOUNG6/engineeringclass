package com.example.computerscience.error;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 统一错误响应类
 * 用于规范API返回的错误信息格式
 */
public class ErrorResponse {
    private String code;              // 错误码
    private String message;           // 错误消息
    private LocalDateTime timestamp;  // 错误发生时间
    private String path;              // 请求路径
    private List<String> details;     // 详细错误信息（可选）

    // 构造方法
    public ErrorResponse(String code, String message, String path) {
        this.code = code;
        this.message = message;
        this.path = path;
        this.timestamp = LocalDateTime.now();
    }

    public ErrorResponse(String code, String message, String path, List<String> details) {
        this(code, message, path);
        this.details = details;
    }

    // Getter和Setter方法
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public List<String> getDetails() {
        return details;
    }

    public void setDetails(List<String> details) {
        this.details = details;
    }
}