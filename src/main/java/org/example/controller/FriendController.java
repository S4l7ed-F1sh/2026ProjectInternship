package org.example.controller;

import org.example.dto.friend.FriendRequestDTO;
import org.example.dto.friend.FriendshipDTO;
import org.example.dto.user.UserDTO;
import org.example.dto.common.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    @PostMapping("/requests")
    public ApiResponse<FriendshipDTO> sendFriendRequest(
            @RequestBody FriendRequestDTO dto) {
        // 发送好友请求
    }

    @PutMapping("/requests/{requestId}/accept")
    public ApiResponse<Void> acceptFriendRequest(@PathVariable String requestId) {
        // 接受好友请求
    }

    @GetMapping
    public ApiResponse<List<UserDTO>> getFriends() {
        // 获取好友列表
    }
}
