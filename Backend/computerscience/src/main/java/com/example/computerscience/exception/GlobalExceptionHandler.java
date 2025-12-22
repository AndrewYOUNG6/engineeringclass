package com.example.computerscience.exception;

import com.example.computerscience.model.FileUploadResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.security.access.AccessDeniedException;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器，确保所有异常都返回JSON格式的响应，而不是HTML错误页面
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理方法不支持异常 (405)
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        logger.error("请求方法不支持: {}", e.getMessage());
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "请求方法不支持: " + e.getMethod());
        return new ResponseEntity<>(response, HttpStatus.METHOD_NOT_ALLOWED);
    }

    /**
     * 处理权限不足异常 (401/403)
     * 根据用户要求，返回 401 Unauthorized (也可以是 403 Forbidden)
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDeniedException(AccessDeniedException e) {
        logger.error("权限验证失败: {}", e.getMessage());
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "权限不足: " + e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    /**
     * 处理文件上传大小超限异常
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<FileUploadResponse> handleMaxSizeException(MaxUploadSizeExceededException e) {
        logger.error("文件上传大小超过限制: {}", e.getMessage(), e);
        FileUploadResponse response = new FileUploadResponse();
        response.setSuccess(false);
        response.setMessage("文件大小超过限制");
        return new ResponseEntity<>(response, HttpStatus.PAYLOAD_TOO_LARGE);
    }

    /**
     * 处理输入长度超限异常
     */
    @ExceptionHandler(InputLengthExceededException.class)
    public ResponseEntity<Map<String, Object>> handleInputLengthExceeded(InputLengthExceededException e) {
        logger.warn("输入长度超过限制: {}", e.getMessage());
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.PAYLOAD_TOO_LARGE);
    }

    /**
     * 处理资源冲突异常（重复邮箱、用户名等）
     */
    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<Map<String, Object>> handleResourceConflict(ResourceConflictException e) {
        logger.warn("资源冲突: {}", e.getMessage());
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    /**
     * 处理数据库完整性约束违反异常（唯一性约束等）
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        logger.warn("数据库完整性约束违反: {}", e.getMessage());
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        
        String message = e.getMessage();
        // 检查是否是唯一性约束违反
        if (message != null) {
            if (message.contains("email") || message.contains("邮箱") || message.contains("Duplicate entry")) {
                response.put("message", "该邮箱已被注册");
            } else if (message.contains("username") || message.contains("用户名")) {
                response.put("message", "该用户名已被使用");
            } else {
                response.put("message", "数据冲突，请检查输入信息");
            }
        } else {
            response.put("message", "数据冲突，请检查输入信息");
        }
        
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    /**
     * 处理请求体过大异常（Spring框架级别）
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        String message = e.getMessage();
        // 检查是否是请求体过大导致的异常
        if (message != null && (message.contains("exceeded") || message.contains("too large") || 
            message.contains("Payload Too Large") || message.contains("413"))) {
            logger.warn("请求体过大: {}", message);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "请求体过大，超过允许的最大长度");
            return new ResponseEntity<>(response, HttpStatus.PAYLOAD_TOO_LARGE);
        }
        // 其他情况继续抛出，由其他异常处理器处理
        throw e;
    }

    /**
     * 处理404未找到异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<FileUploadResponse> handleNotFound(NoHandlerFoundException e) {
        logger.error("请求的资源不存在: {}", e.getMessage());
        FileUploadResponse response = new FileUploadResponse();
        response.setSuccess(false);
        response.setMessage("请求的API不存在");
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException e) {
        logger.error("运行时错误: {}", e.getMessage(), e);
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "操作失败: " + e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * 处理所有其他异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleAllExceptions(Exception e) {
        logger.error("服务器内部错误: {}", e.getMessage(), e);
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "服务器内部错误: " + e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}