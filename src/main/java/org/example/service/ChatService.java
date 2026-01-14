package org.example.service;

import org.example.domain.Chat;
import org.example.dto.chat.GroupChatCreateDTO;

import java.util.List;

public interface ChatService {
    Chat createPrivateChat(String user1Id, String user2Id);
    Chat createGroupChat(String creatorId, GroupChatCreateDTO dto);
    void addToChat(String chatId, String userId, String operatorId);
    void removeFromChat(String chatId, String userId, String operatorId);
    void updateChatSettings(String chatId, Chat.ChatSettings settings, String operatorId);
    List<Chat> getUserChats(String userId);
}
