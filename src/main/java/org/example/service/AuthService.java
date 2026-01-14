package org.example.service;

import org.example.dto.auth.*;
import org.example.dto.user.UserLoginDTO;
import org.example.dto.validation.ValidationCodeDTO;
import org.example.dto.validation.ValidationCodeVerifyDTO;

import java.util.List;

public interface AuthService {

    /**
     * 用户登录
     */
    LoginResultDTO login(UserLoginDTO dto);

    /**
     * 用户登出
     */
    void logout(String token);

    /**
     * 验证令牌有效性
     */
    String validateToken(String token);

    /**
     * 生成WebSocket令牌
     */
    WebSocketTokenDTO generateWebSocketToken(String userId);

    /**
     * 验证WebSocket令牌
     */
    String validateWebSocketToken(String token);

    /**
     * 刷新令牌
     */
    TokenDTO refreshToken(String refreshToken);

    /**
     * 验证令牌详情
     */
    TokenValidationDTO validateTokenDetails(String token);

    /**
     * 发送验证码
     */
    void sendVerificationCode(ValidationCodeDTO dto);

    /**
     * 验证验证码
     */
    boolean verifyCode(ValidationCodeVerifyDTO dto);

    /**
     * 获取用户所有活跃会话
     */
    List<UserSessionDTO> getUserSessions(String userId);

    /**
     * 登出指定会话
     */
    void logoutSession(String userId, String sessionId);
}
