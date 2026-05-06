package com.xzy.kb.common;

import java.time.LocalDateTime;

/**
 * 全局统一接口返回结构。
 */
public class ResultVO<T> {

    private int code;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    public ResultVO() {
    }

    public ResultVO(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public static <T> ResultVO<T> success(T data) {
        return new ResultVO<>(0, "success", data);
    }

    /**
     * 无数据返回时使用，避免 Controller 直接拼 JSON。
     */
    public static ResultVO<Void> success() {
        return new ResultVO<>(0, "success", null);
    }

    public static <T> ResultVO<T> fail(int code, String message) {
        return new ResultVO<>(code, message, null);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
