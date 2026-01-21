package org.example.server.dto.chat;

import lombok.Getter;
import lombok.Setter;
import org.example.server.domain.Chat;
import org.example.server.dto.message.MessageDTO;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter
public class ChatDTO {
    private String chatId;
    private Chat.ChatType type;
    private String name;
    private String avatar;
    private String description;
    private String creatorId;
    private String creatorName;
    private LocalDateTime createdAt;
    private String lastMessageId;
    private MessageDTO lastMessage;
    private LocalDateTime lastActivity;
    private int memberCount;
    private int unreadCount;
    private Chat.ChatSettings settings;
    private short priority;
    private List<ChatMemberDTO> members;

    public static ChatDTO fromChat(Chat chat) {
        ChatDTO dto = new ChatDTO();
        dto.setChatId(chat.getChatId());
        dto.setType(chat.getType());
        dto.setName(chat.getName());
        dto.setAvatar(chat.getAvatar());
        dto.setCreatorId(chat.getCreatorId());
        dto.setCreatedAt(chat.getCreatedAt());
        dto.setLastMessageId(chat.getLastMessageId());
        dto.setSettings(chat.getSettings());
        dto.setMemberCount(chat.getMemberIds() != null ? chat.getMemberIds().size() : 0);
        dto.setPriority(chat.getSettings() != null ? chat.getSettings().getPriority() : 0);
        return dto;
    }
}
