package com.example.mqdlq.exception;

/**
 * 业务校验失败（如库存不足、状态不合法）
 */
public class BusinessCheckException extends RuntimeException {

    public BusinessCheckException(String message) {
        super(message);
    }

    public BusinessCheckException(String message, Throwable cause) {
        super(message, cause);
    }
}
