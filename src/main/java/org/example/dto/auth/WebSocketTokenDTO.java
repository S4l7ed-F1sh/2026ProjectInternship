package org.example.dto.auth;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
public class WebSocketTokenDTO {
    private String wsToken;
    private LocalDateTime expiresAt;
    private String wsUrl;
}
