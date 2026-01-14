package org.example.service.impl;

import org.example.domain.Message;
import org.example.dto.message.MessageSendDTO;
import org.example.service.MessageService;

import java.util.List;

public class MessageServiceImpl implements MessageService {

    @Override
    public Message sendMessage(MessageSendDTO dto) {
        return null;
    }

    @Override
    public void forwardMessage(String messageId, List<String> targetChatIds) {

    }

    @Override
    public void deleteMessage(String messageId, String userId) {

    }

    @Override
    public List<Message> getChatHistory(String chatId, int page, int size) {
        return List.of();
    }

    @Override
    public void markAsRead(String messageId, String userId) {

    }

    @Override
    public void distributeMessage(Message message) {

    }
}