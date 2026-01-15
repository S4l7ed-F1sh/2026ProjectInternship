package org.example.service.impl;

import org.example.config.ServerConfig;
import org.example.domain.User;
import org.example.dto.auth.*;
import org.example.dto.user.UserLoginDTO;
import org.example.dto.validation.ValidationCodeDTO;
import org.example.dto.validation.ValidationCodeVerifyDTO;
import org.example.repository.UserRepository;
import org.example.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServerConfig serverConfig;

    // Simple in-memory token storage (for demo purposes)
    private final Map<String, String> tokenToUserId = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> tokenExpiry = new ConcurrentHashMap<>();
    private final Map<String, String> wsTokenToUserId = new ConcurrentHashMap<>();

    @Override
    public LoginResultDTO login(UserLoginDTO dto) {
        // Simple login: assume identifier/password is valid if user exists and password matches
        // In real app, verify password hash
        Optional<User> userOpt = userRepository.findByUsername(dto.getIdentifier());
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(dto.getIdentifier());
        }
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (dto.getPassword().equals(user.getPassword())) {  // Simple password check (plaintext for demo)
                String token = UUID.randomUUID().toString();
                String refreshToken = UUID.randomUUID().toString();

                tokenToUserId.put(token, user.getUserId());
                tokenExpiry.put(token, LocalDateTime.now().plusHours(1)); // 1 hour expiry

                LoginResultDTO result = new LoginResultDTO();
                result.setUserId(user.getUserId());
                result.setUsername(user.getUsername());
                result.setAccessToken(token);
                result.setRefreshToken(refreshToken);
                result.setAccessTokenExpiry(LocalDateTime.now().plusHours(1));
                result.setRefreshTokenExpiry(LocalDateTime.now().plusDays(7));

                return result;
            }
        }
        throw new RuntimeException("Invalid credentials");
    }

    @Override
    public void logout(String token) {
        tokenToUserId.remove(token);
        tokenExpiry.remove(token);
    }

    @Override
    public String validateToken(String token) {
        if (tokenToUserId.containsKey(token) && tokenExpiry.get(token).isAfter(LocalDateTime.now())) {
            return tokenToUserId.get(token);
        }
        throw new RuntimeException("Invalid token");
    }

    @Override
    public WebSocketTokenDTO generateWebSocketToken(String userId) {
        String wsToken = UUID.randomUUID().toString();
        wsTokenToUserId.put(wsToken, userId);

        WebSocketTokenDTO dto = new WebSocketTokenDTO();
        dto.setWsToken(wsToken);
        dto.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        dto.setWsUrl(serverConfig.getWsUrl());

        return dto;
    }

    @Override
    public String validateWebSocketToken(String token) {
        return wsTokenToUserId.get(token);
    }

    @Override
    public TokenDTO refreshToken(String refreshToken) {
        // Simple refresh: generate new token
        String token = UUID.randomUUID().toString();
        String newRefreshToken = UUID.randomUUID().toString();

        TokenDTO dto = new TokenDTO();
        dto.setAccessToken(token);
        dto.setRefreshToken(newRefreshToken);
        dto.setAccessTokenExpiresIn(3600);
        dto.setRefreshTokenExpiresIn(604800); // 7 days

        return dto;
    }

    @Override
    public TokenValidationDTO validateTokenDetails(String token) {
        TokenValidationDTO dto = new TokenValidationDTO();
        dto.setValid(tokenToUserId.containsKey(token) && tokenExpiry.get(token).isAfter(LocalDateTime.now()));
        if (dto.isValid()) {
            dto.setUserId(tokenToUserId.get(token));
        }
        return dto;
    }

    @Override
    public void sendVerificationCode(ValidationCodeDTO dto) {
        // Dummy implementation
    }

    @Override
    public boolean verifyCode(ValidationCodeVerifyDTO dto) {
        // Dummy implementation
        return true;
    }

    @Override
    public List<UserSessionDTO> getUserSessions(String userId) {
        // Dummy implementation
        return new ArrayList<>();
    }

    @Override
    public void logoutSession(String userId, String sessionId) {
        // Dummy implementation
    }
}
