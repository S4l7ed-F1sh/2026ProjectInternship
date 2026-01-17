package org.example.server.service.implementation;

import org.example.server.service.AuthService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单的 AuthService 实现（仅用于连接验证）
 */
@Service
public class AuthServiceImpl implements AuthService {

    // 简单内存存储 token -> userId（作业项目简化）
    private final Map<String, String> tokenStore = new ConcurrentHashMap<>();

    public AuthServiceImpl() {
        // 初始化一些测试 token
        tokenStore.put("simple-token", "user123");
        tokenStore.put("token456", "user456");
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
