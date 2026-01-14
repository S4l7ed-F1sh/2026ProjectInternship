package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.dto.auth.*;
import org.example.dto.common.ApiResponse;
import org.example.dto.validation.ValidationCodeDTO;
import org.example.dto.validation.ValidationCodeVerifyDTO;
import org.example.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@Validated
@Slf4j
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 刷新令牌
     */
    @PostMapping("/refresh-token")
    public ApiResponse<TokenDTO> refreshToken(@Valid @RequestBody RefreshTokenDTO dto) {
        TokenDTO tokens = authService.refreshToken(dto.getRefreshToken());
        return ApiResponse.success(tokens, "Successfully refreshed token");
    }

    /**
     * 验证令牌
     */
    @PostMapping("/validate-token")
    public ApiResponse<TokenValidationDTO> validateToken(@RequestParam String token) {
        TokenValidationDTO result = authService.validateTokenDetails(token);
        return ApiResponse.success(result);
    }

    /**
     * 发送验证码（注册、找回密码等）
     */
    @PostMapping("/send-verification-code")
    public ApiResponse<Void> sendVerificationCode(@Valid @RequestBody ValidationCodeDTO dto) {
        authService.sendVerificationCode(dto);
        return ApiResponse.success(null, "Verification code sent");
    }

    /**
     * 验证验证码
     */
    @PostMapping("/verify-code")
    public ApiResponse<Boolean> verifyCode(@Valid @RequestBody ValidationCodeVerifyDTO dto) {
        boolean isValid = authService.verifyCode(dto);
        return ApiResponse.success(isValid, isValid ? "successful" : "failed");
    }

    /**
     * 获取用户所有活跃会话
     */
    @GetMapping("/sessions")
    public ApiResponse<List<UserSessionDTO>> getUserSessions(@RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);
        List<UserSessionDTO> sessions = authService.getUserSessions(userId);
        return ApiResponse.success(sessions);
    }

    /**
     * 登出指定会话
     */
    @DeleteMapping("/sessions/{sessionId}")
    public ApiResponse<Void> logoutSession(@PathVariable String sessionId,
                                           @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);
        authService.logoutSession(userId, sessionId);
        return ApiResponse.success(null, "Session " + sessionId + " logged out");
    }
}
