package com.domino.exception;

/**
 * 业务异常类
 * 用于表示业务逻辑错误
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}