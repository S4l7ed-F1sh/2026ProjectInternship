package org.example.server.dto.connection;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 通用消息 DTO
 */
@Builder
@Getter @Setter
public class MessageDTO {
    private String type; // 消息类型，如 "chat", "notification"
    private String content; // 消息内容
    private long timestamp; // 时间戳
}
