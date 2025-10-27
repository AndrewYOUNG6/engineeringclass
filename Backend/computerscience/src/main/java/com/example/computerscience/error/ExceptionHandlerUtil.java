package com.example.computerscience.error;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/**
 * 异常处理工具类
 * 提供统一的异常处理和转换功能
 */
public class ExceptionHandlerUtil {
    
    /**
     * 将异常信息转换为错误响应
     */
    public static ErrorResponse convertToErrorResponse(Exception e, String path) {
        if (e instanceof BusinessException) {
            BusinessException businessEx = (BusinessException) e;
            return new ErrorResponse(
                    businessEx.getErrorCode(),
                    businessEx.getMessage(),
                    path,
                    getErrorDetails(businessEx)
            );
        //业务异常：使用原有的错误码和消息
        } else {
            // 非业务异常，返回通用错误信息
            return new ErrorResponse(
                    "SYSTEM_ERROR",
                    "系统内部错误，请稍后重试",
                    path,
                    getErrorDetails(e)
            );
        }
    }

    /**
     * 获取异常的详细信息
     */
    private static List<String> getErrorDetails(Exception e) {
        List<String> details = new ArrayList<>();
        
        // 获取异常栈信息的前5行作为详细信息
        StackTraceElement[] stackTrace = e.getStackTrace();
        for (int i = 0; i < Math.min(5, stackTrace.length); i++) {
            details.add(stackTrace[i].toString());
        }
        
        // 如果是业务异常，添加额外的详细信息
        if (e instanceof BusinessException && ((BusinessException) e).getErrorDetails() != null) {
            details.add("错误详情: " + ((BusinessException) e).getErrorDetails());
        }
        
        return details;
    }

    /**
     * 获取异常的根因
     */
    //错误和异常的父类
    public static Throwable getRootCause(Throwable throwable) {
        Throwable cause;
        Throwable result = throwable;

        while ((cause = result.getCause()) != null && cause != result) {
            result = cause;
        }

        return result;
    }

    /**
     * 格式化异常信息，用于日志记录
     */
    public static String formatException(Exception e) {
        StringJoiner joiner = new StringJoiner("\n");
        joiner.add("异常类型: " + e.getClass().getName());
        joiner.add("异常消息: " + e.getMessage());
        
        if (e instanceof BusinessException) {
            BusinessException businessEx = (BusinessException) e;
            joiner.add("错误码: " + businessEx.getErrorCode());
            if (businessEx.getErrorDetails() != null) {
                joiner.add("详细信息: " + businessEx.getErrorDetails());
            }
        }
        
        // 添加异常栈信息
        joiner.add("异常栈:");
        Arrays.stream(e.getStackTrace())
              .limit(10)
              .forEach(element -> joiner.add("  " + element.toString()));
        
        return joiner.toString();
    }
}