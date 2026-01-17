package org.example.server.dto.connection;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 连接响应 DTO
 */
@Builder
@Getter @Setter
public class ConnectionResponseDTO {
    private boolean success;
    private String message;
    private String sessionId; // 会话 ID
}
