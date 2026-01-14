package org.example.dto.message;

import lombok.Getter;
import lombok.Setter;
import org.example.domain.Message;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter @Setter
public class MessageDTO {
    private String messageId;
    private String senderId;
    private String senderName;
    private String senderAvatar;
    private String chatId;
    private Message.MessageType type;
    private String content;
    private LocalDateTime timestamp;
    private Message.MessageStatus status;
    private String parentId;
    private MessageDTO parentMessage; // 引用的父消息
    private Map<String, Object> metadata;      // 扩展元数据
    private List<MessageReactionDTO> reactions;       // 消息反应
    private List<ReadReceiptDTO> readReceipts; // 已读回执

    public static MessageDTO fromMessage(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setMessageId(message.getMessageId());
        dto.setSenderId(message.getSenderId());
        dto.setChatId(message.getChatId());
        dto.setType(message.getType());
        dto.setContent(message.getContent());
        dto.setTimestamp(message.getTimestamp());
        dto.setStatus(message.getStatus());
        dto.setParentId(message.getParentId());
        return dto;
    }

}
