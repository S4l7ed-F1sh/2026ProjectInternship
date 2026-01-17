package org.example.server.dto.notification;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Builder
@Getter @Setter
public class NotificationDTO {
    private String notificationId;
    private String type;
    private String title;
    private String content;
    private Map<String, Object> data;
    private String senderId;
    private String senderName;
    private String senderAvatar;
    private boolean isRead;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
    private String actionUrl;      // click-and-jump url link
}
