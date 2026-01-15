package org.example.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.example.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Component
@Slf4j
public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    @Autowired
    private AuthService authService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        if (!(request instanceof ServletServerHttpRequest)) {
            return false;
        }

        ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
        HttpServletRequest httpRequest = servletRequest.getServletRequest();

        try {
            // 1. 从请求参数或Header获取token
            String token = extractToken(httpRequest);
            if (token == null) {
                log.warn("WebSocket握手失败: 未提供token");
                return false;
            }

            // 2. 验证token
            String userId = authService.validateWebSocketToken(token);
            if (userId == null) {
                log.warn("WebSocket握手失败: 无效的token");
                return false;
            }

            // 3. 将用户ID存入attributes
            attributes.put("userId", userId);
            attributes.put("token", token);

            log.info("WebSocket握手成功: userId={}", userId);
            return true;

        } catch (Exception e) {
            log.error("WebSocket握手异常", e);
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 握手后的处理
    }

    private String extractToken(HttpServletRequest request) {
        // 1. 尝试从查询参数获取
        String token = request.getParameter("token");
        if (token != null) {
            return token;
        }

        // 2. 尝试从Header获取
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }

        // 3. 尝试从Sec-WebSocket-Protocol获取
        String protocol = request.getHeader("Sec-WebSocket-Protocol");
        if (protocol != null && protocol.contains("Bearer")) {
            String[] parts = protocol.split(",");
            for (String part : parts) {
                if (part.trim().startsWith("Bearer ")) {
                    return part.trim().substring(7);
                }
            }
        }

        return null;
    }
}