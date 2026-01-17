package org.example.server.dto.notification;

import lombok.Getter;
import lombok.Setter;
import org.example.server.dto.message.MessageDTO;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Getter @Setter
public class PushMessage {
    private String type;           // MESSAGE/FRIEND_REQUEST/CHAT_INVITE
    private String id;             // 消息ID
    private String title;          // 推送标题
    private String content;        // 推送内容
    private Map<String, Object> data; // 附加数据
    private LocalDateTime timestamp;
    private int badgeCount;        // 角标数量

    // target user
    private String targetUserId;
    private String targetDeviceId; // 指定设备

    // push settings
    private boolean silent;        // 是否静默
    private int priority;          // 优先级
    private int ttl;               // 过期时间（秒）

    // 静态工厂方法
    public static PushMessage connectionSuccess(String userId) {
        PushMessage message = new PushMessage();
        message.setType("CONNECTION_SUCCESS");
        message.setTitle("Connection Success");
        message.setContent("WebSocket connection success");
        message.setTimestamp(LocalDateTime.now());
        message.setData(new HashMap<>());
        message.getData().put("userId", userId);
        return message;
    }

    // constructor
    public static PushMessage messageNotification(MessageDTO message) {
        PushMessage push = new PushMessage();
        push.setType("MESSAGE");
        push.setId(message.getMessageId());
        push.setTitle("Message from " + message.getSenderId()); // 使用 senderId 作为标题
        push.setContent(message.getContent());
        push.setTimestamp(message.getTimestamp());
        push.setData(new HashMap<>());
        push.getData().put("message", message);
        push.getData().put("chatId", message.getChatId());
        return push;
    }
}
