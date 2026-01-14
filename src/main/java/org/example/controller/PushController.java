package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.dto.connection.ConnectRequest;
import org.example.dto.connection.ReadReceiptMessage;
import org.example.dto.connection.TypingMessage;
import org.example.dto.notification.PushMessage;
import org.example.exception.AuthenticationException;
import org.example.service.AuthService;
import org.example.service.PushService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@RestController
@RequestMapping("/api/v1/push")
@Slf4j
public class PushController {

    private final PushService pushService;
    private final AuthService authService;

    @Autowired
    public PushController(PushService pushService, AuthService authService) {
        this.pushService = pushService;
        this.authService = authService;
    }

    /**
     * WebSocket连接端点
     */
    @MessageMapping("/connect")
    @SendToUser("/queue/messages")
    public PushMessage connect(@Header("Authorization") String token,
                               @Payload ConnectRequest request) {
        String userId = authService.validateWebSocketToken(token);

        // 建立连接
        pushService.userConnected(userId, request.getSessionId(), request.getDeviceInfo());

        // 发送连接成功的确认消息
        return PushMessage.connectionSuccess(userId);
    }

    /**
     * 断开连接处理
     */
    @EventListener
    public void handleWebSocketDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();
        pushService.userDisconnected(sessionId);
    }

    /**
     * 接收客户端的心跳
     */
    @MessageMapping("/heartbeat")
    public void heartbeat(@Header("Authorization") String token) {
        String userId = authService.validateWebSocketToken(token);
        pushService.updateHeartbeat(userId);
    }

    /**
     * 发送已读回执（通过WebSocket）
     */
    @MessageMapping("/read-receipt")
    public void sendReadReceipt(@Header("Authorization") String token,
                                @Payload ReadReceiptMessage message) {
        String userId = authService.validateWebSocketToken(token);

        if (!userId.equals(message.getUserId())) {
            throw AuthenticationException.permissionDenied("只能发送自己的已读回执");
        }

        pushService.sendReadReceipt(message);
    }

    /**
     * 发送输入状态（正在输入）
     */
    @MessageMapping("/typing")
    public void sendTypingStatus(@Header("Authorization") String token,
                                 @Payload TypingMessage message) {
        String userId = authService.validateWebSocketToken(token);

        if (!userId.equals(message.getUserId())) {
            throw AuthenticationException.permissionDenied("只能发送自己的输入状态");
        }

        pushService.sendTypingStatus(message);
    }
}