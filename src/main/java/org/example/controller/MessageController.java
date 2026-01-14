package org.example.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @PostMapping
    public ApiResponse<MessageDTO> sendMessage(@RequestBody MessageSendDTO dto) {
        // 发送消息
    }

    @PostMapping("/{messageId}/forward")
    public ApiResponse<Void> forwardMessage(
            @PathVariable String messageId,
            @RequestBody ForwardMessageDTO dto) {
        // 转发消息
    }

    @GetMapping("/chat/{chatId}")
    public ApiResponse<PageResponse<MessageDTO>> getChatHistory(
            @PathVariable String chatId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        // 获取聊天历史
    }
}
