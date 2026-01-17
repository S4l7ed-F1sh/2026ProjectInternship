package org.example.server.connection;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.server.dto.connection.ConnectionRequestDTO;
import org.example.server.dto.connection.ConnectionResponseDTO;
import org.example.server.dto.connection.MessageDTO;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URI;
import java.util.Base64;
import java.util.Scanner;

/**
 * 简单的客户端连接示例（用于测试公网连接）
 * 在实际客户端项目中，这部分应在客户端实现。
 */
public class SimpleClient {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        // 从 server.properties 读取公网地址（假设已配置）
        String wsUrl = "ws://your-cloud-public-ip:8080/ws"; // 替换为实际 IP

        StandardWebSocketClient client = new StandardWebSocketClient();
        WebSocketSession session = client.doHandshake(new TextWebSocketHandler() {
            @Override
            protected void handleTextMessage(WebSocketSession session, TextMessage message) {
                String payload = message.getPayload();
                String decoded = decrypt(payload);
                System.out.println("Received: " + decoded);
            }
        }, null, URI.create(wsUrl)).get();

        // 发送连接请求
        ConnectionRequestDTO request = ConnectionRequestDTO.builder()
                .token("simple-token") // 简单 token
                .userId("user123")
                .build();
        String json = objectMapper.writeValueAsString(request);
        String encrypted = encrypt(json);
        session.sendMessage(new TextMessage(encrypted));

        // 等待响应，然后发送消息
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("Enter message: ");
            String input = scanner.nextLine();
            MessageDTO msg = MessageDTO.builder()
                    .type("chat")
                    .content(input)
                    .timestamp(System.currentTimeMillis())
                    .build();
            json = objectMapper.writeValueAsString(msg);
            encrypted = encrypt(json);
            session.sendMessage(new TextMessage(encrypted));
        }
    }

    // 简单加密：Base64
    private static String encrypt(String data) {
        return Base64.getEncoder().encodeToString(data.getBytes());
    }

    // 简单解密：Base64
    private static String decrypt(String data) {
        return new String(Base64.getDecoder().decode(data));
    }
}
