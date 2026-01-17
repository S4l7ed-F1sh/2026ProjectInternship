package org.example.server.exception;

/**
 * 聊天相关异常
 */
public class ChatException extends BaseException {
    public ChatException(String code, String message) {
        super(code, message, 400);
    }

    // 常用静态工厂方法
    public static ChatException notFound(String chatId) {
        ChatException ex = new ChatException("CHAT_NOT_FOUND",
                String.format("Chat Not Found: %s", chatId));
        ex.addDetail("chatId", chatId);
        return ex;
    }

    public static ChatException notMember(String chatId, String userId) {
        ChatException ex = new ChatException("NOT_CHAT_MEMBER",
                String.format("Not Chat Member: userId=%s, chatId=%s", userId, chatId));
        ex.addDetail("chatId", chatId);
        ex.addDetail("userId", userId);
        return ex;
    }

    public static ChatException memberLimitExceeded(String chatId) {
        ChatException ex = new ChatException("CHAT_MEMBER_LIMIT_EXCEEDED",
                "Chat Member Limit Exceeded");
        ex.addDetail("chatId", chatId);
        return ex;
    }

    public static ChatException invalidOperation(String operation) {
        return new ChatException("INVALID_CHAT_OPERATION",
                String.format("Invalid Chat Operation: %s", operation));
    }
}
