package com.example.computerscience.exception;

/**
 * 输入长度超限异常
 * 当输入字符串长度超过允许的最大值时抛出此异常
 */
public class InputLengthExceededException extends RuntimeException {
    
    private final int maxLength;
    private final int actualLength;
    
    public InputLengthExceededException(String message, int maxLength, int actualLength) {
        super(message);
        this.maxLength = maxLength;
        this.actualLength = actualLength;
    }
    
    public InputLengthExceededException(String message) {
        super(message);
        this.maxLength = 0;
        this.actualLength = 0;
    }
    
    public int getMaxLength() {
        return maxLength;
    }
    
    public int getActualLength() {
        return actualLength;
    }
}

