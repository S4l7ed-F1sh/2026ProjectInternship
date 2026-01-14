package org.example.service;

import org.example.domain.Message;
import org.example.dto.message.MessageDeleteDTO;
import org.example.dto.message.MessageQueryDTO;
import org.example.dto.message.MessageSendDTO;
import org.example.dto.message.UnreadCountDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface MessageService {
    // send message
    Message sendMessage(MessageSendDTO dto);

    // search history message
    Page<Message> getChatHistory(MessageQueryDTO query);

    // forward message
    void forwardMessage(String messageId, List<String> targetChatIds);

    // delete a message
    void deleteMessage(MessageDeleteDTO dto);

    // mark a message as read
    void markAsRead(String messageId, String userId);
    // mark all chat message as read
    void markChatAsRead(String chatId, String userId);

    // get unread count for all chat
    UnreadCountDTO getUnreadCount(String userId);
    // get unread count
    int getChatUnreadCount(String chatId, String userId);

    // search for messages
    Page<Message> searchMessages(MessageQueryDTO query, String userId);
}