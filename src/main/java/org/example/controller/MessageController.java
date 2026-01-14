package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.domain.Message;
import org.example.dto.common.ApiResponse;
import org.example.dto.common.PageResult;
import org.example.dto.message.*;
import org.example.exception.AuthenticationException;
import org.example.exception.ChatException;
import org.example.service.AuthService;
import org.example.service.ChatService;
import org.example.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.List;

@RestController
@RequestMapping("/api/v1/messages")
@Validated
@Slf4j
public class MessageController {

    private final MessageService messageService;
    private final ChatService chatService;
    private final AuthService authService;

    @Autowired
    public MessageController(MessageService messageService, ChatService chatService,
                             AuthService authService) {
        this.messageService = messageService;
        this.chatService = chatService;
        this.authService = authService;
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
            @RequestParam(required = false) LocalDateTime before,
            @RequestParam(required = false) LocalDateTime after,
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
        query.setEndTime(before);
        query.setStartTime(after);

        Page<Message> messages = messageService.getChatHistory(query);
        List<MessageDTO> messageDTOs = messages.getContent().stream()
                .map(MessageDTO::fromMessage)
                .collect(Collectors.toList());

        PageResult<MessageDTO> result = new PageResult<>(
                messageDTOs, page, size, messages.getTotalElements(), messages.getTotalPages()
        );

        return ApiResponse.success(result);
    }

    /**
     * 转发消息
     */
    @PostMapping("/{messageId}/forward")
    public ApiResponse<Void> forwardMessage(@PathVariable String messageId,
                                            @Valid @RequestBody ForwardMessageDTO dto,
                                            @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getOperatorId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        // 验证操作者是否有权限转发这些聊天
        for (String chatId : dto.getTargetChatIds()) {
            if (!chatService.isMember(chatId, userId)) {
                throw ChatException.notMember(chatId, userId);
            }
        }

        messageService.forwardMessage(messageId, dto.getTargetChatIds());
        return ApiResponse.success(null, "Successfully forward message");
    }

    /**
     * 删除消息
     */
    @DeleteMapping("/{messageId}")
    public ApiResponse<Void> deleteMessage(@PathVariable String messageId,
                                           @RequestParam String chatId,
                                           @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        MessageDeleteDTO dto = new MessageDeleteDTO();
        dto.setChatId(chatId);
        dto.setMessageId(messageId);
        dto.setUserId(userId);

        // 只能删除自己的消息
        messageService.deleteMessage(dto);
        return ApiResponse.success(null, "Successfully deleted");
    }

    /**
     * 标记消息为已读
     */
    @PostMapping("/{messageId}/read")
    public ApiResponse<Void> markAsRead(@PathVariable String messageId,
                                        @RequestParam String chatId,
                                        @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        // 验证是否为聊天成员
        if (!chatService.isMember(chatId, userId)) {
            throw ChatException.notMember(chatId, userId);
        }

        messageService.markAsRead(messageId, userId);
        return ApiResponse.success(null, "Marked as read");
    }

    /**
     * 获取未读消息统计
     */
    @GetMapping("/unread/count")
    public ApiResponse<UnreadCountDTO> getUnreadCount(@RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        UnreadCountDTO count = messageService.getUnreadCount(userId);
        return ApiResponse.success(count);
    }

    /**
     * 搜索消息
     */
    @GetMapping("/search")
    public ApiResponse<PageResult<MessageDTO>> searchMessages(
            @RequestParam String keyword,
            @RequestParam(required = false) String chatId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader("Authorization") String token) {

        String userId = authService.validateToken(token);

        if (chatId != null && !chatService.isMember(chatId, userId)) {
            throw ChatException.notMember(chatId, userId);
        }

        MessageQueryDTO query = new MessageQueryDTO();
        query.setKeyword(keyword);
        query.setChatId(chatId);
        query.setPage(page);
        query.setSize(size);

        Page<Message> messages = messageService.searchMessages(query, userId);
        List<MessageDTO> messageDTOs = messages.getContent().stream()
                .map(MessageDTO::fromMessage)
                .collect(Collectors.toList());

        PageResult<MessageDTO> result = new PageResult<>(
                messageDTOs, page, size, messages.getTotalElements(), messages.getTotalPages()
        );

        return ApiResponse.success(result);
    }
}
