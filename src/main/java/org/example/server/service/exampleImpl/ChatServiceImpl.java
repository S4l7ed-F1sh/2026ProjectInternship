package org.example.server.service.exampleImpl;

import org.example.server.domain.Chat;
import org.example.server.dto.chat.*;
import org.example.server.service.ChatService;

import java.util.List;

public class ChatServiceImpl implements ChatService {
    @Override
    public Chat createPrivateChat(PrivateChatCreateDTO dto) {
        return null;
    }

    @Override
    public Chat createGroupChat(GroupChatCreateDTO dto) {
        return null;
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
