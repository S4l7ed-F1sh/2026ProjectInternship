package org.example.server.dto.message;

import lombok.Getter;
import lombok.Setter;
import org.example.server.domain.Message;

import java.time.LocalDateTime;

@Getter @Setter
public class MessageQueryDTO {
    private String chatId;
    private String senderId;
    private String keyword;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Message.MessageType type;
    private boolean onlyImportant;
    private boolean onlyUnread;
    private String sortBy = "timestamp";
    private String sortOrder = "desc";
    private int page = 0;
    private int size = 50;

    public boolean hasTimeRange() {
        return startTime != null && endTime != null;
    }
}
