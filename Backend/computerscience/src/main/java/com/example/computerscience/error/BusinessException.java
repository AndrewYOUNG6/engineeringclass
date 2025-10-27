package com.example.computerscience.error;

/**
 * 业务异常类
 * 用于封装业务逻辑错误，包含错误码和错误消息
 */
public class BusinessException extends RuntimeException {
    private final String errorCode;//错误代码
    private final String errorDetails;//错误详细

    // 构造方法
    public BusinessException(String message) {
        super(message);
        this.errorCode = "BUSINESS_ERROR";
        this.errorDetails = null;
    }
//错误码
    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.errorDetails = null;
    }

    public BusinessException(String errorCode, String message, String errorDetails) {
        super(message);
        this.errorCode = errorCode;
        this.errorDetails = errorDetails;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "BUSINESS_ERROR";
        this.errorDetails = null;
    }

    // Getter方法
    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorDetails() {
        return errorDetails;
    }
}