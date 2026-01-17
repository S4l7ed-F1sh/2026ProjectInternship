package org.example.server.exception;

/**
 * 消息相关异常
 */
public class MessageException extends BaseException {
    public MessageException(String code, String message) {
        super(code, message, 400);
    }

    // 常用静态工厂方法
    public static MessageException notFound(String messageId) {
        MessageException ex = new MessageException("MESSAGE_NOT_FOUND",
                String.format("Message Not Found: %s", messageId));
        ex.addDetail("messageId", messageId);
        return ex;
    }

    public static MessageException deliveryFailed(String messageId, String reason) {
        MessageException ex = new MessageException("MESSAGE_DELIVERY_FAILED",
                String.format("Message Delivery Failed: %s", reason));
        ex.addDetail("messageId", messageId);
        ex.addDetail("reason", reason);
        return ex;
    }

    public static MessageException invalidContent() {
        return new MessageException("INVALID_MESSAGE_CONTENT", "Invalid Message Content");
    }

    public static MessageException rateLimitExceeded(String userId) {
        MessageException ex = new MessageException("MESSAGE_RATE_LIMIT_EXCEEDED",
                "Message Rate Limit Exceeded");
        ex.addDetail("userId", userId);
        return ex;
    }
}
