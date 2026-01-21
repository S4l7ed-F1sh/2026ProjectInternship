package org.example.server.service.implementation;

import org.example.server.domain.Message;
import org.example.server.dto.message.MessageDeleteDTO;
import org.example.server.dto.message.MessageQueryDTO;
import org.example.server.dto.message.MessageSendDTO;
import org.example.server.dto.message.UnreadCountDTO;
import org.example.server.repository.MessageRepository;
import org.example.server.repository.implementation.MessageRepositoryImplementation;
import org.example.server.service.MessageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class MessageServiceImplementation implements MessageService {

    private final MessageRepository messageRepository;

    public MessageServiceImplementation() {
        this.messageRepository = new MessageRepositoryImplementation();
    }

    public MessageServiceImplementation(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @Override
    public Message sendMessage(MessageSendDTO dto) {
        String messageId = UUID.randomUUID().toString();
        Message message = Message.builder()
                .messageId(messageId)
                .senderId(dto.getSenderId())
                .chatId(dto.getChatId())
                .type(dto.getType() != null ? dto.getType() : Message.MessageType.TEXT)
                .content(dto.getContent())
                .timestamp(LocalDateTime.now())
                .status(Message.MessageStatus.SENT)
                .parentId(dto.getParentId())
                .build();

        return messageRepository.save(message);
    }

    @Override
    public Page<Message> getChatHistory(MessageQueryDTO query) {
        List<Message> messages = messageRepository.findByChatId(query.getChatId());
        // Simple pagination: since we have all messages, slice them
        int start = query.getPage() * query.getSize();
        int end = Math.min(start + query.getSize(), messages.size());
        List<Message> pageContent = messages.subList(start, end);
        return new PageImpl<>(pageContent, PageRequest.of(query.getPage(), query.getSize()), messages.size());
    }

    @Override
    public void forwardMessage(String messageId, List<String> targetChatIds) {
        Message original = messageRepository.findById(messageId).orElseThrow(() -> new RuntimeException("Message not found"));
        for (String chatId : targetChatIds) {
            Message forwarded = Message.builder()
                    .messageId(UUID.randomUUID().toString())
                    .senderId(original.getSenderId())
                    .chatId(chatId)
                    .type(original.getType())
                    .content(original.getContent())
                    .timestamp(LocalDateTime.now())
                    .status(Message.MessageStatus.SENT)
                    .parentId(original.getMessageId())
                    .build();
            messageRepository.save(forwarded);
        }
    }

    @Override
    public void deleteMessage(MessageDeleteDTO dto) {
        messageRepository.deleteById(dto.getMessageId());
    }

    @Override
    public void markAsRead(String messageId, String userId) {
        messageRepository.markAsRead(messageId, userId);
    }

    @Override
    public void markChatAsRead(String chatId, String userId) {
        // Mark all messages in chat as read (simplified: assume all are read)
        List<Message> messages = messageRepository.findByChatId(chatId);
        for (Message msg : messages) {
            messageRepository.markAsRead(msg.getMessageId(), userId);
        }
    }

    @Override
    public UnreadCountDTO getUnreadCount(String userId) {
        // Simplified: return dummy data
        return new UnreadCountDTO();
    }

    @Override
    public int getChatUnreadCount(String chatId, String userId) {
        // Simplified: return 0
        return 0;
    }

    @Override
    public Page<Message> searchMessages(MessageQueryDTO query, String userId) {
        // Simplified: return empty page
        return new PageImpl<>(List.of(), PageRequest.of(query.getPage(), query.getSize()), 0);
    }
}
