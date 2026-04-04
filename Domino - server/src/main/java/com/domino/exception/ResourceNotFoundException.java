package com.domino.exception;

/**
 * 资源未找到异常类
 * 用于表示请求的资源不存在
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}