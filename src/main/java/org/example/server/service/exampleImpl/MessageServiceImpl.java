package org.example.server.service.exampleImpl;

import org.example.server.domain.Message;
import org.example.server.dto.message.MessageDeleteDTO;
import org.example.server.dto.message.MessageQueryDTO;
import org.example.server.dto.message.MessageSendDTO;
import org.example.server.dto.message.UnreadCountDTO;
import org.example.server.service.MessageService;
import org.springframework.data.domain.Page;

import java.util.List;

public class MessageServiceImpl implements MessageService {
    @Override
    public Message sendMessage(MessageSendDTO dto) {
        return null;
    }

    @Override
    public Page<Message> getChatHistory(MessageQueryDTO query) {
        return null;
    }

    @Override
    public void forwardMessage(String messageId, List<String> targetChatIds) {

    }

    @Override
    public void deleteMessage(MessageDeleteDTO dto) {

    }

    @Override
    public void markAsRead(String messageId, String userId) {

    }

    @Override
    public void markChatAsRead(String chatId, String userId) {

    }

    @Override
    public UnreadCountDTO getUnreadCount(String userId) {
        return null;
    }

    @Override
    public int getChatUnreadCount(String chatId, String userId) {
        return 0;
    }

    @Override
    public Page<Message> searchMessages(MessageQueryDTO query, String userId) {
        return null;
    }
}
