package org.example.server.repository;

import org.example.server.domain.Message;

import java.util.List;
import java.util.Optional;

public interface MessageRepository {
    Message save(Message message);
    Optional<Message> findById(String messageId);
    List<Message> findByChatId(String chatId);
    List<Message> findBySenderId(String senderId, int limit, int offset);
    void updateStatus(String messageId, Message.MessageStatus status);
    void deleteById(String messageId);
    long countByChatId(String chatId);

    void markAsDelivered(String messageId, String userId);
    void markAsRead(String messageId, String userId);
}
