package org.example.server.exception;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 基础异常类，所有自定义异常的基类
 */
@Getter
public abstract class BaseException extends RuntimeException {
    private final String code;
    private final String message;
    private final int httpStatus;
    private final Map<String, Object> details;

    public BaseException(String code, String message, int httpStatus) {
        super(message);
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
        this.details = new HashMap<>();
    }

    public BaseException(String code, String message, int httpStatus, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
        this.details = new HashMap<>();
    }

    public void addDetail(String key, Object value) {
        details.put(key, value);
    }
}
