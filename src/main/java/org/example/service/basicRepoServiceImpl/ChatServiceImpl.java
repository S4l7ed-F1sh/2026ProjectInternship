package org.example.service.basicRepoServiceImpl;

import org.example.domain.Chat;
import org.example.dto.chat.*;
import org.example.service.ChatService;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ChatServiceImpl implements ChatService {
    @Override
    public Chat createPrivateChat(PrivateChatCreateDTO dto) {
        Set<String> users = new HashSet<>();
        users.add(dto.getTargetUserId());
        users.add(dto.getCreatorId());
        return Chat.builder()
                .chatId(UUID.randomUUID().toString())
                .type(Chat.ChatType.PRIVATE)
                .name("Default PrivateChat")
                .creatorId(dto.getCreatorId())
                .createdAt(LocalDateTime.now())
                .memberIds(users)
                .settings(new Chat.ChatSettings.Builder().build())
                .build();
    }

    @Override
    public Chat createGroupChat(GroupChatCreateDTO dto) {
        return Chat.builder()
                .chatId(UUID.randomUUID().toString())
                .type(Chat.ChatType.GROUP)
                .name(dto.getName())
                .creatorId(dto.getCreatorId())
                .createdAt(LocalDateTime.now())
                .memberIds(dto.getMemberIds())
                .settings(new Chat.ChatSettings.Builder().build())
                .build();
    }

    @Override
    public List<Chat> getUserChats(String userId) {
        return List.of();
    }

    @Override
    public Chat getChatById(String chatId) {
        return null;
    }

    @Override
    public Chat updateChat(ChatUpdateDTO dto) {
        return null;
    }

    @Override
    public void addToChat(ChatMemberUpdateDTO dto) {

    }

    @Override
    public void removeFromChat(ChatMemberUpdateDTO dto) {

    }

    @Override
    public void updateMember(ChatMemberUpdateDTO dto) {

    }

    @Override
    public List<ChatMemberDTO> getChatMembers(String chatId) {
        return List.of();
    }

    @Override
    public void disbandChat(String chatId, String operatorId) {

    }

    @Override
    public void updateChatSettings(ChatSettingUpdateDTO dto) {

    }

    @Override
    public boolean isMember(String ChatId, String userId) {
        return false;
    }
}
