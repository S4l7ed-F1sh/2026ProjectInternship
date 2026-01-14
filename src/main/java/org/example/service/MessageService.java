package org.example.service;

import org.example.domain.Message;
import org.example.dto.message.MessageSendDTO;

import java.util.List;

public interface MessageService {
    Message sendMessage(MessageSendDTO dto);
    void forwardMessage(String messageId, List<String> targetChatIds);
    void deleteMessage(String messageId, String userId);
    List<Message> getChatHistory(String chatId, int page, int size);
    void markAsRead(String messageId, String userId);

    void distributeMessage(Message message);
}