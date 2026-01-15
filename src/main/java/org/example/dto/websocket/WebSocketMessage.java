package org.example.dto.websocket;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter @Setter
public class WebSocketMessage {
    private String type;      // 消息类型
    private String requestId; // 请求ID（用于响应匹配）
    private Map<String, Object> data; // 消息数据

    // 常用消息类型常量
    public static class Type {
        public static final String HEARTBEAT = "HEARTBEAT";
        public static final String HEARTBEAT_RESPONSE = "HEARTBEAT_RESPONSE";
        public static final String SEND_MESSAGE = "SEND_MESSAGE";
        public static final String MESSAGE_SENT = "MESSAGE_SENT";
        public static final String NEW_MESSAGE = "NEW_MESSAGE";
        public static final String READ_RECEIPT = "READ_RECEIPT";
        public static final String TYPING = "TYPING";
        public static final String CONNECTION_SUCCESS = "CONNECTION_SUCCESS";
        public static final String ERROR = "ERROR";
        public static final String PUSH_MESSAGE = "PUSH_MESSAGE";
    }
}