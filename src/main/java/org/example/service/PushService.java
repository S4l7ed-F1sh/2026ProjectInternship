package org.example.service;

import org.example.connection.ConnectionSession;
import org.example.dto.connection.TypingMessage;
import org.example.dto.notification.PushMessage;
import org.example.dto.connection.ReadReceiptMessage;

import java.util.Map;

public interface PushService {

    /**
     * 用户连接建立
     */
    void userConnected(String userId, String sessionId, Map<String, Object> deviceInfo);

    /**
     * 用户断开连接
     */
    void userDisconnected(String sessionId);

    /**
     * 更新用户心跳
     */
    void updateHeartbeat(String userId);

    /**
     * 发送已读回执
     */
    void sendReadReceipt(ReadReceiptMessage message);

    /**
     * 发送输入状态
     */
    void sendTypingStatus(TypingMessage message);

    /**
     * 推送消息给指定用户
     */
    void pushMessage(String userId, PushMessage message);

    /**
     * 广播消息给聊天所有成员
     */
    void broadcastToChat(String chatId, PushMessage message, String excludeUserId);

    /**
     * 检查用户是否在线
     */
    boolean isUserOnline(String userId);

    /**
     * 获取用户会话信息
     */
    ConnectionSession getSession(String userId);
}
