package org.example.server.repository.exampleImpl;

import org.example.server.domain.Message;
import org.example.server.repository.MessageRepository;

import java.util.List;
import java.util.Optional;

public class MessageRepositoryImpl implements MessageRepository {
    @Override
    public Message save(Message message) {
        return null;
    }

    @Override
    public Optional<Message> findById(String messageId) {
        return Optional.empty();
    }

    @Override
    public List<Message> findByChatId(String chatId) {
        return List.of();
    }

    @Override
    public List<Message> findBySenderId(String senderId, int limit, int offset) {
        return List.of();
    }

    @Override
    public void updateStatus(String messageId, Message.MessageStatus status) {

    }

    @Override
    public void deleteById(String messageId) {

    }

    @Override
    public long countByChatId(String chatId) {
        return 0;
    }

    @Override
    public void markAsDelivered(String messageId, String userId) {

    }

    @Override
    public void markAsRead(String messageId, String userId) {

    }
}
