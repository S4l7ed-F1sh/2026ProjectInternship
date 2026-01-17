package org.example.server.repository;

import org.example.server.domain.Chat;

import java.util.List;
import java.util.Optional;

public interface ChatRepository {
    Chat save(Chat chat);
    Optional<Chat> findById(String chatId);
    List<Chat> findByMemberId(String userId);
    void addMember(String chatId, String userId);
    void removeMember(String chatId, String userId);
    boolean isMember(String chatId, String userId);
    void updateLastMessage(String chatId, String messageId);
    void deleteById(String chatId);
}
