package org.example.server.dto.connection;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 连接请求 DTO
 */
@Builder
@Getter @Setter
public class ConnectionRequestDTO {
    private String token;  // 简单验证 token
    private String userId; // 用户 ID
}
