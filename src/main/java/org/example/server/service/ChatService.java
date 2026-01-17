package org.example.server.service;

import org.example.server.domain.Chat;
import org.example.server.dto.chat.*;

import java.util.List;

public interface ChatService {
    // create chat
    Chat createPrivateChat(PrivateChatCreateDTO dto);
    Chat createGroupChat(GroupChatCreateDTO dto);

    // get user chats
    List<Chat> getUserChats(String userId);

    // get chat by id
    Chat getChatById(String chatId);

    // update chat
    Chat updateChat(ChatUpdateDTO dto);

    // add/remove member
    void addToChat(ChatMemberUpdateDTO dto);
    void removeFromChat(ChatMemberUpdateDTO dto);

    // update member
    void updateMember(ChatMemberUpdateDTO dto);

    // get member list
    List<ChatMemberDTO> getChatMembers(String chatId);

    // disband chat
    void disbandChat(String chatId, String operatorId);

    // update chat settings
    void updateChatSettings(ChatSettingUpdateDTO dto);

    boolean isMember(String ChatId, String userId);
}
