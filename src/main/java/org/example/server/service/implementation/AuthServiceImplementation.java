package org.example.server.service.implementation;

import org.example.server.service.AuthService;
import org.example.server.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单的 AuthService 实现（仅用于连接验证）
 */
@Service
public class AuthServiceImplementation implements AuthService {

    // 简单内存存储 token -> userId（作业项目简化）
    private final Map<String, String> tokenStore = new ConcurrentHashMap<>();
    private final UserService userService;

    @Autowired
    public AuthServiceImplementation(UserService userService) {
        this.userService = userService;
    }

    @Override
    public String login(String identifier, String password) {
        String userId = userService.authenticate(identifier, password);
        String token = UUID.randomUUID().toString();
        tokenStore.put(token, userId);
        return token;
    }

    @Override
    public void logout(String token) {
        tokenStore.remove(token);
    }

    @Override
    public String validateToken(String token) {
        String userId = tokenStore.get(token);
        if (userId == null) {
            throw new RuntimeException("Invalid token");
        }
        return userId;
    }
}
