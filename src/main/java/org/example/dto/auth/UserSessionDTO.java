package org.example.dto.auth;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
public class UserSessionDTO {
    private String sessionId;
    private String deviceInfo;
    private String platform;
    private String clientVersion;
    private LocalDateTime connectedAt;
    private LocalDateTime lastActivity;
    private boolean isActive;
}
