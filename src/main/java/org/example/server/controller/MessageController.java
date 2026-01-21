package org.example.server.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.server.connection.MyWebSocketHandler;
import org.example.server.domain.Message;
import org.example.server.dto.common.ApiResponse;
import org.example.server.dto.common.PageResult;
import org.example.server.dto.message.MessageDeleteDTO;
import org.example.server.dto.message.MessageQueryDTO;
import org.example.server.dto.message.MessageSendDTO;
import org.example.server.dto.message.MessageDTO;
import org.example.server.dto.message.UnreadCountDTO;
import org.example.server.exception.AuthenticationException;
import org.example.server.exception.ChatException;
import org.example.server.service.AuthService;
import org.example.server.service.ChatService;
import org.example.server.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/messages")
@Validated
@Slf4j
public class MessageController {

    private final MessageService messageService;
    private final ChatService chatService;
    private final AuthService authService;
    private final MyWebSocketHandler wsHandler;

    @Autowired
    public MessageController(MessageService messageService, ChatService chatService, AuthService authService, MyWebSocketHandler wsHandler) {
        this.messageService = messageService;
        this.chatService = chatService;
        this.authService = authService;
        this.wsHandler = wsHandler;
    }

    /**
     * 发送消息
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MessageDTO> sendMessage(@Valid @RequestBody MessageSendDTO dto,
                                               @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        // 验证发送者身份
        if (!userId.equals(dto.getSenderId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        // 验证是否为聊天成员
        if (!chatService.isMember(dto.getChatId(), userId)) {
            throw ChatException.notMember(dto.getChatId(), userId);
        }

        Message message = messageService.sendMessage(dto);
        notifyChatMembers(dto.getChatId(), 2); // chat history changed
        return ApiResponse.success(MessageDTO.fromMessage(message), "Successfully sent message");
    }

    /**
     * 获取聊天历史消息
     */
    @GetMapping("/chat/{chatId}")
    public ApiResponse<PageResult<MessageDTO>> getChatHistory(
            @PathVariable String chatId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String before,
            @RequestParam(required = false) String after,
            @RequestHeader("Authorization") String token) {

        String userId = authService.validateToken(token);

        // 验证是否为聊天成员
        if (!chatService.isMember(chatId, userId)) {
            throw ChatException.notMember(chatId, userId);
        }

        MessageQueryDTO query = new MessageQueryDTO();
        query.setChatId(chatId);
        query.setPage(page);
        query.setSize(size);
        query.setEndTime(before != null ? java.time.LocalDateTime.parse(before) : null);
        query.setStartTime(after != null ? java.time.LocalDateTime.parse(after) : null);

        Page<Message> messages = messageService.getChatHistory(query);
        List<MessageDTO> messageDTOs = messages.getContent().stream()
                .map(MessageDTO::fromMessage)
                .toList();
        PageResult<MessageDTO> result = new PageResult<>(messageDTOs, messages.getNumber(), messages.getSize(), messages.getTotalElements(), messages.getTotalPages());
        return ApiResponse.success(result);
    }

    /**
     * 转发消息
     */
    @PostMapping("/{messageId}/forward")
    public ApiResponse<Void> forwardMessage(@PathVariable String messageId,
                                            @RequestParam List<String> targetChatIds,
                                            @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        // 验证用户有权限转发（简化：假设消息发送者可以转发）
        messageService.forwardMessage(messageId, targetChatIds);
        return ApiResponse.success(null, "Successfully forwarded message");
    }

    /**
     * 删除消息
     */
    @DeleteMapping("/{messageId}")
    public ApiResponse<Void> deleteMessage(@PathVariable String messageId,
                                           @RequestParam String userId,
                                           @RequestParam String chatId,
                                           @RequestHeader("Authorization") String token) {
        String currentUserId = authService.validateToken(token);

        if (!currentUserId.equals(userId)) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        MessageDeleteDTO dto = new MessageDeleteDTO();
        dto.setMessageId(messageId);
        dto.setUserId(userId);
        dto.setChatId(chatId);

        messageService.deleteMessage(dto);
        notifyChatMembers(chatId, 2); // chat history changed
        return ApiResponse.success(null, "Successfully deleted message");
    }

    /**
     * 标记消息为已读
     */
    @PostMapping("/{messageId}/read")
    public ApiResponse<Void> markAsRead(@PathVariable String messageId,
                                        @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        messageService.markAsRead(messageId, userId);
        return ApiResponse.success(null, "Successfully marked message as read");
    }

    /**
     * 标记聊天所有消息为已读
     */
    @PostMapping("/chat/{chatId}/read")
    public ApiResponse<Void> markChatAsRead(@PathVariable String chatId,
                                            @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!chatService.isMember(chatId, userId)) {
            throw ChatException.notMember(chatId, userId);
        }

        messageService.markChatAsRead(chatId, userId);
        return ApiResponse.success(null, "Successfully marked chat as read");
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread")
    public ApiResponse<UnreadCountDTO> getUnreadCount(@RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        UnreadCountDTO unread = messageService.getUnreadCount(userId);
        return ApiResponse.success(unread);
    }

    /**
     * 获取聊天未读消息数量
     */
    @GetMapping("/chat/{chatId}/unread")
    public ApiResponse<Integer> getChatUnreadCount(@PathVariable String chatId,
                                                   @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!chatService.isMember(chatId, userId)) {
            throw ChatException.notMember(chatId, userId);
        }

        int count = messageService.getChatUnreadCount(chatId, userId);
        return ApiResponse.success(count);
    }

    /**
     * 搜索消息
     */
    @GetMapping("/search")
    public ApiResponse<PageResult<MessageDTO>> searchMessages(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestHeader("Authorization") String token) {

        String userId = authService.validateToken(token);

        MessageQueryDTO query = new MessageQueryDTO();
        query.setPage(page);
        query.setSize(size);

        Page<Message> messages = messageService.searchMessages(query, userId);
        List<MessageDTO> messageDTOs = messages.getContent().stream()
                .map(MessageDTO::fromMessage)
                .toList();
        PageResult<MessageDTO> result = new PageResult<>(messageDTOs, messages.getNumber(), messages.getSize(), messages.getTotalElements(), messages.getTotalPages());
        return ApiResponse.success(result);
    }

    private void notifyChatMembers(String chatId, int code) {
        try {
            chatService.getChatMembers(chatId).forEach(m -> {
                try {
                    wsHandler.sendCodeToUser(m.getUserId(), code);
                } catch (IOException ignored) {
                }
            });
        } catch (Exception ignored) {
        }
    }
}
