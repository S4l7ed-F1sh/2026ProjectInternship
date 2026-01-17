package org.example.server.exception;

import java.time.Duration;

/**
 * 业务限制异常
 */
public class LimitException extends BaseException {
    public LimitException(String code, String message) {
        super(code, message, 429); // 429 Too Many Requests
    }

    // 常用静态工厂方法
    public static LimitException rateLimitExceeded(String resource, int limit, Duration duration) {
        LimitException ex = new LimitException("RATE_LIMIT_EXCEEDED",
                String.format("Rate Limit Exceeded: %d次/%s", limit, duration));
        ex.addDetail("resource", resource);
        ex.addDetail("limit", limit);
        ex.addDetail("duration", duration.toString());
        return ex;
    }

    public static LimitException quotaExceeded(String resource, int quota) {
        LimitException ex = new LimitException("QUOTA_EXCEEDED",
                String.format("%s Quota Exceeded", resource));
        ex.addDetail("resource", resource);
        ex.addDetail("quota", quota);
        return ex;
    }

    public static LimitException concurrentLimitExceeded(String operation, int limit) {
        LimitException ex = new LimitException("CONCURRENT_LIMIT_EXCEEDED",
                String.format("Concurrent Limit Exceeded: %d", limit));
        ex.addDetail("operation", operation);
        ex.addDetail("limit", limit);
        return ex;
    }
}
