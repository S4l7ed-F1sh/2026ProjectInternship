package org.example.server.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.server.connection.MyWebSocketHandler;
import org.example.server.domain.Chat;
import org.example.server.dto.chat.*;
import org.example.server.dto.common.ApiResponse;
import org.example.server.exception.AuthenticationException;
import org.example.server.exception.ChatException;
import org.example.server.exception.ValidationException;
import org.example.server.service.AuthService;
import org.example.server.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/chats")
@Validated
@Slf4j
public class ChatController {

    private final ChatService chatService;
    private final AuthService authService;
    private final MyWebSocketHandler wsHandler;

    @Autowired
    public ChatController(ChatService chatService, AuthService authService, MyWebSocketHandler wsHandler) {
        this.chatService = chatService;
        this.authService = authService;
        this.wsHandler = wsHandler;
    }

    /**
     * 创建私聊
     */
    @PostMapping("/private")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ChatDTO> createPrivateChat(@Valid @RequestBody PrivateChatCreateDTO dto,
                                                  @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getCreatorId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        // 不能和自己聊天
        if (userId.equals(dto.getTargetUserId())) {
            throw ChatException.invalidOperation("you can't create a private chat with yourself");
        }

        Chat chat = chatService.createPrivateChat(dto);
        notifyChatMembers(chat.getChatId(), 1); // chat list changed
        return ApiResponse.success(ChatDTO.fromChat(chat), "Successfully created a private chat");
    }

    /**
     * 创建群聊
     */
    @PostMapping("/group")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ChatDTO> createGroupChat(@Valid @RequestBody GroupChatCreateDTO dto,
                                                @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getCreatorId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        // 创建者必须在成员列表中
        if (!dto.getMemberIds().contains(userId)) {
            dto.getMemberIds().add(userId);
        }

        Chat chat = chatService.createGroupChat(dto);
        notifyChatMembers(chat.getChatId(), 1); // chat list changed
        return ApiResponse.success(ChatDTO.fromChat(chat), "Successfully created a group chat");
    }

    /**
     * 获取用户的聊天列表
     */
    @GetMapping
    public ApiResponse<List<ChatDTO>> getUserChats(@RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        List<Chat> chats = chatService.getUserChats(userId);
        List<ChatDTO> chatDTOs = chats.stream()
                .map(ChatDTO::fromChat)
                .collect(Collectors.toList());

        return ApiResponse.success(chatDTOs);
    }

    /**
     * 获取聊天详情
     */
    @GetMapping("/{chatId}")
    public ApiResponse<ChatDTO> getChat(@PathVariable String chatId,
                                        @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        // 验证是否为聊天成员
        if (!chatService.isMember(chatId, userId)) {
            throw ChatException.notMember(chatId, userId);
        }

        Chat chat = chatService.getChatById(chatId);
        return ApiResponse.success(ChatDTO.fromChat(chat));
    }

    /**
     * 更新聊天信息
     */
    @PutMapping("/{chatId}")
    public ApiResponse<ChatDTO> updateChat(@PathVariable String chatId,
                                           @Valid @RequestBody ChatUpdateDTO dto,
                                           @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getOperatorId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        // 验证操作者是否为聊天成员且有权限
        if (!chatService.isMember(chatId, userId)) {
            throw ChatException.notMember(chatId, userId);
        }

        Chat chat = chatService.updateChat(dto);
        return ApiResponse.success(ChatDTO.fromChat(chat), "Successfully updated a chat profile");
    }

    /**
     * 添加聊天成员
     */
    @PostMapping("/{chatId}/members")
    public ApiResponse<Void> addMember(@PathVariable String chatId,
                                       @Valid @RequestBody ChatMemberUpdateDTO dto,
                                       @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getOperatorId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        chatService.addToChat(dto);
        notifyChatMembers(chatId, 1); // membership changed affects chat list
        return ApiResponse.success(null, "Successfully added member to chat");
    }

    /**
     * 移除聊天成员
     */
    @DeleteMapping("/{chatId}/members/{targetUserId}")
    public ApiResponse<Void> removeMember(@PathVariable String chatId,
                                          @PathVariable String targetUserId,
                                          @RequestParam String operatorId,
                                          @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(operatorId)) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        ChatMemberUpdateDTO dto = new ChatMemberUpdateDTO();
        dto.setChatId(chatId);
        dto.setTargetUserId(targetUserId);
        dto.setOperatorId(operatorId);

        chatService.removeFromChat(dto);
        notifyChatMembers(chatId, 1); // membership changed affects chat list
        return ApiResponse.success(null, "Successfully removed a member from the chat");
    }

    /**
     * 更新成员信息
     */
    @PutMapping("/{chatId}/members/{targetUserId}")
    public ApiResponse<Void> updateMember(@PathVariable String chatId,
                                          @PathVariable String targetUserId,
                                          @Valid @RequestBody ChatMemberUpdateDTO dto,
                                          @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getOperatorId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        if (!targetUserId.equals(dto.getTargetUserId())) {
            throw ValidationException.invalidParameter("targetUserId", "路径参数和请求体中的用户ID不一致");
        }

        chatService.updateMember(dto);
        return ApiResponse.success(null, "Successfully updated a member to chat");
    }

    /**
     * 获取聊天成员列表
     */
    @GetMapping("/{chatId}/members")
    public ApiResponse<List<ChatMemberDTO>> getChatMembers(@PathVariable String chatId,
                                                           @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        // 验证是否为聊天成员
        if (!chatService.isMember(chatId, userId)) {
            throw ChatException.notMember(chatId, userId);
        }

        List<ChatMemberDTO> members = chatService.getChatMembers(chatId);
        return ApiResponse.success(members);
    }

    /**
     * 退出聊天
     */
    @PostMapping("/{chatId}/leave")
    public ApiResponse<Void> leaveChat(@PathVariable String chatId,
                                       @RequestParam String userId,
                                       @RequestHeader("Authorization") String token) {
        String currentUserId = authService.validateToken(token);

        if (!currentUserId.equals(userId)) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        ChatMemberUpdateDTO dto = new ChatMemberUpdateDTO();
        dto.setChatId(chatId);
        dto.setTargetUserId(userId);
        dto.setOperatorId(userId);

        chatService.removeFromChat(dto);
        notifyChatMembers(chatId, 1); // membership changed affects chat list
        return ApiResponse.success(null, "Successfully leaved a chat");
    }

    /**
     * 解散聊天（仅群主）
     */
    @DeleteMapping("/{chatId}")
    public ApiResponse<Void> disbandChat(@PathVariable String chatId,
                                         @RequestParam String operatorId,
                                         @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(operatorId)) {
            throw AuthenticationException.permissionDenied("操作者身份不符");
        }

        chatService.disbandChat(chatId, operatorId);
        notifyChatMembers(chatId, 1); // chat list changed for all members
        return ApiResponse.success(null, "Successfully deleted a chat");
    }

    /**
     * 更改群聊设置
     */
    @PostMapping("/{chatId}/update-chat-settings")
    public ApiResponse<Void> updateChatSettings(@PathVariable String chatId,
                                                @Valid @RequestBody ChatSettingUpdateDTO dto,
                                                @RequestHeader String token) {
        String userId = authService.validateToken(token);

        if (!chatService.isMember(chatId, userId)) {
            throw AuthenticationException.permissionDenied("Operator is not member of chat");
        }

        if (!userId.equals(dto.getOperatorId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        chatService.updateChatSettings(dto);
        return ApiResponse.success(null, "Successfully updated chat settings");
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
