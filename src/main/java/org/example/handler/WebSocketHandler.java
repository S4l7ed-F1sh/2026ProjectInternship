package org.example.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.example.connection.ConnectionManager;
import org.example.connection.WebSocketConnectionSession;
import org.example.domain.Message;
import org.example.dto.message.MessageDTO;
import org.example.dto.message.MessageSendDTO;
import org.example.dto.websocket.WebSocketMessage;
import org.example.service.AuthService;
import org.example.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
@Slf4j
public class WebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private ConnectionManager connectionManager;

    @Autowired
    private MessageService messageService;

    @Autowired
    private AuthService authService;

    // 存储所有活跃的连接
    private final ConcurrentMap<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, String> userIdToSessionId = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String userId = (String) session.getAttributes().get("userId");
        if (userId == null) {
            log.error("连接建立失败: 未找到用户ID");
            try {
                session.close(CloseStatus.NOT_ACCEPTABLE);
            } catch (IOException e) {
                log.error("关闭连接失败", e);
            }
            return;
        }

        String sessionId = session.getId();
        sessions.put(sessionId, session);
        userIdToSessionId.put(userId, sessionId);

        // 通知连接管理器
        connectionManager.userConnected(userId, new WebSocketConnectionSession(session));

        log.info("WebSocket连接建立: userId={}, sessionId={}, remote={}",
                userId, sessionId, session.getRemoteAddress());

        // 发送连接成功的消息
        sendConnectionSuccess(session, userId);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String userId = (String) session.getAttributes().get("userId");
        if (userId == null) {
            log.warn("收到未知用户的消息");
            return;
        }

        String payload = message.getPayload();
        log.debug("收到消息: userId={}, message={}", userId, payload);

        try {
            // 解析消息
            WebSocketMessage wsMessage = parseMessage(payload);
            if (wsMessage == null) {
                sendError(session, "消息格式错误");
                return;
            }

            // 处理不同类型的消息
            handleWebSocketMessage(userId, wsMessage, session);

        } catch (Exception e) {
            log.error("处理WebSocket消息异常", e);
            sendError(session, "服务器内部错误");
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        String userId = (String) session.getAttributes().get("userId");
        log.error("WebSocket传输错误: userId={}", userId, exception);

        if (session.isOpen()) {
            try {
                session.close(CloseStatus.SERVER_ERROR);
            } catch (IOException e) {
                log.error("关闭连接失败", e);
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = (String) session.getAttributes().get("userId");
        String sessionId = session.getId();

        sessions.remove(sessionId);
        if (userId != null) {
            userIdToSessionId.remove(userId);
            connectionManager.userDisconnected(userId);
        }

        log.info("WebSocket连接关闭: userId={}, sessionId={}, status={}",
                userId, sessionId, status);
    }

    private void handleWebSocketMessage(String userId, WebSocketMessage message, WebSocketSession session) {
        switch (message.getType()) {
            case "HEARTBEAT":
                handleHeartbeat(userId, session);
                break;
            case "SEND_MESSAGE":
                handleSendMessage(userId, message.getData(), session);
                break;
            case "READ_RECEIPT":
                handleReadReceipt(userId, message.getData(), session);
                break;
//            case "TYPING":
//                handleTyping(userId, message.getData(), session);
//                break;
//            case "SUBSCRIBE":
//                handleSubscribe(userId, message.getData(), session);
//                break;
//            case "UNSUBSCRIBE":
//                handleUnsubscribe(userId, message.getData(), session);
//                break;
            default:
                sendError(session, "不支持的消息类型: " + message.getType());
        }
    }

    private void handleHeartbeat(String userId, WebSocketSession session) {
        // 更新心跳时间
        connectionManager.updateHeartbeat(userId);

        // 发送心跳响应
        WebSocketMessage response = new WebSocketMessage();
        response.setType("HEARTBEAT_RESPONSE");
        response.setData(Map.of("timestamp", System.currentTimeMillis()));

        sendMessage(session, response);
    }

    private void handleSendMessage(String userId, Map<String, Object> data, WebSocketSession session) {
        try {
            MessageSendDTO dto = new MessageSendDTO.Builder()
                    .withSenderId(userId)
                    .withChatId((String) data.get("chatId"))
                    .withContent((String) data.get("content"))
                    .withType(Message.MessageType.TEXT)
                    .build();

            // 调用消息服务发送消息
            MessageDTO message = MessageDTO.fromMessage(messageService.sendMessage(dto));

            // 发送成功响应
            WebSocketMessage response = new WebSocketMessage();
            response.setType("MESSAGE_SENT");
            response.setData(Map.of(
                    "messageId", message.getMessageId(),
                    "timestamp", message.getTimestamp()
            ));

            sendMessage(session, response);

        } catch (Exception e) {
            log.error("发送消息失败", e);
            sendError(session, "发送消息失败: " + e.getMessage());
        }
    }

    private void handleReadReceipt(String userId, Map<String, Object> data, WebSocketSession session) {
        try {
            String messageId = (String) data.get("messageId");
            String chatId = (String) data.get("chatId");

            messageService.markAsRead(messageId, userId);

            // 可以广播给发送者（可选）
            // ...

        } catch (Exception e) {
            log.error("处理已读回执失败", e);
        }
    }

    private void sendConnectionSuccess(WebSocketSession session, String userId) {
        WebSocketMessage message = new WebSocketMessage();
        message.setType("CONNECTION_SUCCESS");
        message.setData(Map.of(
                "userId", userId,
                "timestamp", System.currentTimeMillis(),
                "serverTime", LocalDateTime.now().toString()
        ));

        sendMessage(session, message);
    }

    private void sendError(WebSocketSession session, String error) {
        WebSocketMessage message = new WebSocketMessage();
        message.setType("ERROR");
        message.setData(Map.of("message", error));

        sendMessage(session, message);
    }

    public void sendToUser(String userId, WebSocketMessage message) {
        String sessionId = userIdToSessionId.get(userId);
        if (sessionId == null) {
            log.debug("用户不在线: userId={}", userId);
            return;
        }

        WebSocketSession session = sessions.get(sessionId);
        if (session == null || !session.isOpen()) {
            log.debug("用户会话不存在或已关闭: userId={}", userId);
            return;
        }

        sendMessage(session, message);
    }

    public void broadcastToChat(String chatId, WebSocketMessage message, String excludeUserId) {
        // 这里需要获取聊天的所有成员
        // 然后调用sendToUser给每个在线成员发送消息（排除excludeUserId）
        // 需要ChatService支持
    }

    private void sendMessage(WebSocketSession session, WebSocketMessage message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(json));
        } catch (IOException e) {
            log.error("发送WebSocket消息失败", e);
        }
    }

    private WebSocketMessage parseMessage(String json) {
        try {
            return objectMapper.readValue(json, WebSocketMessage.class);
        } catch (Exception e) {
            log.error("解析WebSocket消息失败", e);
            return null;
        }
    }

    @Autowired
    private ObjectMapper objectMapper;
}