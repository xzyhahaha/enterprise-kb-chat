package com.xzy.kb.exception;

/**
 * 业务异常，用于返回可读的错误信息。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
