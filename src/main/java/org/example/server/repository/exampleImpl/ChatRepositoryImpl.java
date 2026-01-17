package org.example.server.repository.exampleImpl;

import org.example.server.domain.Chat;
import org.example.server.repository.ChatRepository;

import java.util.List;
import java.util.Optional;

public class ChatRepositoryImpl implements ChatRepository {
    @Override
    public Chat save(Chat chat) {
        return null;
    }

    @Override
    public Optional<Chat> findById(String chatId) {
        return Optional.empty();
    }

    @Override
    public List<Chat> findByMemberId(String userId) {
        return List.of();
    }

    @Override
    public void addMember(String chatId, String userId) {

    }

    @Override
    public void removeMember(String chatId, String userId) {

    }

    @Override
    public boolean isMember(String chatId, String userId) {
        return false;
    }

    @Override
    public void updateLastMessage(String chatId, String messageId) {

    }

    @Override
    public void deleteById(String chatId) {

    }
}
