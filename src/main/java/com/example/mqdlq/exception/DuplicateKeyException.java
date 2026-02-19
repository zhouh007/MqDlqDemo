package com.example.mqdlq.exception;

/**
 * 模拟主键/唯一约束冲突，用于幂等拦截场景
 */
public class DuplicateKeyException extends RuntimeException {

    public DuplicateKeyException(String message) {
        super(message);
    }
}
