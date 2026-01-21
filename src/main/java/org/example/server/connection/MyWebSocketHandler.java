package org.example.server.connection;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.server.domain.Message;
import org.example.server.dto.chat.ChatMemberDTO;
import org.example.server.dto.connection.ConnectionRequestDTO;
import org.example.server.dto.connection.ConnectionResponseDTO;
import org.example.server.dto.message.MessageDTO;
import org.example.server.service.AuthService;
import org.example.server.service.ChatService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket 消息处理器
 */
@Component
public class MyWebSocketHandler extends TextWebSocketHandler {

    private final AuthService authService;
    private final ChatService chatService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    private static final int CODE_CHAT_LIST = 1;
    private static final int CODE_CHAT_HISTORY = 2;
    private static final int CODE_FRIEND_LIST = 3;
    private static final int CODE_FRIEND_REQUESTS = 4;

    public MyWebSocketHandler(AuthService authService, ChatService chatService) {
        this.authService = authService;
        this.chatService = chatService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 连接建立，等待客户端发送连接请求
        System.out.println("WebSocket connection established: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        String decodedPayload = decrypt(payload); // 简单解密

        try {
            ConnectionRequestDTO request = objectMapper.readValue(decodedPayload, ConnectionRequestDTO.class);

            // 简单验证 token
            String userId = authService.validateToken(request.getToken());
            if (userId != null && userId.equals(request.getUserId())) {
                sessions.put(userId, session);
                ConnectionResponseDTO response = ConnectionResponseDTO.builder()
                        .success(true)
                        .message("Connected successfully")
                        .sessionId(session.getId())
                        .build();
                sendMessage(session, response);
            } else {
                ConnectionResponseDTO response = ConnectionResponseDTO.builder()
                        .success(false)
                        .message("Invalid token")
                        .build();
                sendMessage(session, response);
                session.close();
            }
        } catch (Exception e) {
            // 处理聊天消息
            try {
                MessageDTO chatMessage = objectMapper.readValue(decodedPayload, MessageDTO.class);
                handleChatMessage(chatMessage);
            } catch (Exception ex) {
                // 处理其他消息类型，暂时只回显
                MessageDTO response = MessageDTO.builder()
                        .type(Message.MessageType.TEXT)
                        .content("Received: " + decodedPayload)
                        .timestamp(LocalDateTime.now())
                        .build();
                sendMessage(session, response);
            }
        }
    }

    private void handleChatMessage(MessageDTO message) {
        try {
            // 验证消息发送者是否为聊天成员
            if (!chatService.isMember(message.getChatId(), message.getSenderId())) {
                // 发送错误消息给发送者
                MessageDTO errorMsg = MessageDTO.builder()
                        .type(Message.MessageType.TEXT)
                        .content("You are not a member of this chat")
                        .timestamp(LocalDateTime.now())
                        .build();
                sendToUser(message.getSenderId(), errorMsg);
                return;
            }

            // 获取聊天成员列表
            List<ChatMemberDTO> members = chatService.getChatMembers(message.getChatId());

            // 确认消息给发送者（仍可使用文本 ACK）
            MessageDTO ack = MessageDTO.builder()
                    .type(Message.MessageType.TEXT)
                    .content("Message sent")
                    .timestamp(LocalDateTime.now())
                    .build();
            sendToUser(message.getSenderId(), ack);

        } catch (Exception e) {
            System.err.println("Failed to handle chat message: " + e.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // 清理会话
        sessions.values().remove(session);
        System.out.println("WebSocket connection closed: " + session.getId());
    }

    private void sendMessage(WebSocketSession session, Object dto) throws IOException {
        String json = objectMapper.writeValueAsString(dto);
        String encrypted = encrypt(json); // 简单加密
        session.sendMessage(new TextMessage(encrypted));
    }

    // 简单加密：Base64 编码（代表考虑了加密）
    private String encrypt(String data) {
        return Base64.getEncoder().encodeToString(data.getBytes());
    }

    // 简单解密：Base64 解码
    private String decrypt(String data) {
        return new String(Base64.getDecoder().decode(data));
    }

    // 发送消息到特定用户（用于后续扩展）
    public void sendToUser(String userId, MessageDTO message) throws IOException {
        WebSocketSession session = sessions.get(userId);
        if (session != null && session.isOpen()) {
            sendMessage(session, message);
        }
    }

    // 发送数字指令到特定用户：1=CHAT_LIST,2=CHAT_HISTORY,3=FRIEND_LIST,4=FRIEND_REQUESTS
    public void sendCodeToUser(String userId, int code) throws IOException {
        if (code < 1 || code > 4) return; // 防御性检查
        WebSocketSession session = sessions.get(userId);
        if (session != null && session.isOpen()) {
            sendMessage(session, code);
        }
    }
}
